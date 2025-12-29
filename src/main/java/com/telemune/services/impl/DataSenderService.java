package com.telemune.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Base64;

import javax.annotation.PreDestroy;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.telemune.bean.GlobalObject;
import com.telemune.bean.UserRequestData;
import com.telemune.component.FileLogWriter;

import TlvLib.TLVAppInterface;

@Service
public class DataSenderService {

	private static final Logger logger = LoggerFactory.getLogger(DataSenderService.class);
	private volatile boolean running = true;

	private Socket socket;
	private DataOutputStream streamSendData;

	private static final String ALGORITHM = "AES";
	private static final String SECRET_KEY = "MySuperSecretKey"; // 16-byte key for AES-128

	@Autowired
	private SocketService socketService;

	@Autowired
	private FileLogWriter fileLogWriter;

	String msisdn = null;

	public void sendToClientLoop() {
		logger.info("Inside sendToClientLoop =========");
		while (running) {
			try {
				UserRequestData dataElement = new UserRequestData();
				dataElement = (UserRequestData) GlobalObject.datasendque.take();
				logger.info(" [ " + dataElement.getUser_msisdn() + " ] sendToClientLoop =========");
				logger.info("Data taken from queue: {}", dataElement.toString());
				processAndSendData(dataElement);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				logger.warn("DataSenderService loop interrupted");
				break;
			} catch (Exception e) {
				logger.error("Error in DataSenderService loop", e);
			}
		}
		closeResources();
	}

	private void processAndSendData(UserRequestData dataElement) {
		logger.info(
				" [ " + dataElement.getUser_msisdn()
						+ " ] Inside processAndSendData() for Dialog ID: {} and UserRequestData: {}",
				dataElement.getDialog_id(), dataElement);

		try {
			TLVAppInterface sendRequest = new TLVAppInterface();
			ByteArrayOutputStream sendBuf = new ByteArrayOutputStream();

//			String userData = dataElement.isEncrypted() ? DataSenderService.encrypt(dataElement.getUser_data())
//					: dataElement.getUser_data();

			// Logging individual fields
			
			 String userData;
		        if (dataElement.isEncrypted()) {
		            // Encrypt first, then use UTF-8
		            userData = DataSenderService.encrypt(dataElement.getUser_data());
		        } else {
		            userData = dataElement.getUser_data(); // raw UTF-8 string
		        }

			sendRequest.setData(1, dataElement.getUser_msisdn());
			sendRequest.setData(2, userData);
			sendRequest.setData(3, dataElement.getOp_code());
			sendRequest.setData(4, dataElement.getDialog_id());
			sendRequest.setData(8, dataElement.getShort_code());
			sendRequest.setData(10, dataElement.getSessionId());
			sendRequest.setData(14, dataElement.getErrCode());
			sendRequest.setData(11, dataElement.isPush() ? 1 : 0);

			sendRequest.encode(sendBuf);
			sendToSocket(sendBuf, dataElement.getUser_msisdn());

			logger.info(
					"[{}] Preparing TLV Packet => msisdn={}, opCode={}, dialogId={}, shortCode={}, sessionId={}, userData={}",
					dataElement.getUser_msisdn(), dataElement.getUser_msisdn(), dataElement.getOp_code(),
					dataElement.getDialog_id(), dataElement.getShort_code(), dataElement.getSessionId(), userData);

		} catch (Exception e) {
			logger.error("Error processing data element", e);
		} finally {
			if (dataElement.getOp_code() == 4 || dataElement.getOp_code() == 11) {
				try {
					fileLogWriter.logFinalStatus(dataElement);
				} catch (Exception ex) {
					logger.error("Error in logFinalStatus()", ex);
				}
			}
		}
	}

	private void sendToSocket(ByteArrayOutputStream sendBuf, String msisdn) throws Exception {
		socket = socketService.getSocket();
		logger.info("[" + msisdn + "] Inside sendToSocket() *****************");
		logger.info("[{}] Inside sendToSocket(), final packet length={} bytes", msisdn, sendBuf.size());
		if (socket == null || socket.isClosed()) {
			logger.error("Socket is not connected");
			return;
		}
		streamSendData = new DataOutputStream(socket.getOutputStream());

		byte[] len = intToByteArray(sendBuf.size());
		streamSendData.write(len);
//		logger.info("Length bytes sent: {} (Hex: {})", sendBuf.size(), bytesToHex(len));

		byte[] actualData = sendBuf.toByteArray();

		streamSendData.write(actualData);
		logger.info("[" + msisdn + "] Data written to stream successfully.");
	}

	private byte[] intToByteArray(int value) {
		return new byte[] { (byte) (value >> 24), (byte) (value >> 16), (byte) (value >> 8), (byte) value };
	}

	public static String encrypt(String data) throws Exception {
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, getSecretKeySpec());
		byte[] encryptedBytes = cipher.doFinal(data.getBytes());
		return Base64.getEncoder().encodeToString(encryptedBytes);
	}

	private static SecretKeySpec getSecretKeySpec() {
		byte[] keyBytes = SECRET_KEY.getBytes();
		return new SecretKeySpec(keyBytes, ALGORITHM);
	}

	public void stopService() {
		running = false;
		closeResources();
		logger.info("DataSenderService stopped successfully");
	}

	@PreDestroy
	public void onDestroy() {
		stopService();
	}

	private void closeResources() {
		try {
			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
			if (streamSendData != null) {
				streamSendData.close();
			}
		} catch (Exception e) {
			logger.error("Error closing resources", e);
		}
	}
}
