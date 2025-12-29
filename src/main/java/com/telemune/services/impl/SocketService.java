package com.telemune.services.impl;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.Executor;

import javax.annotation.PostConstruct;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.telemune.bean.EncriptDecript;
import com.telemune.bean.GlobalObject;
import com.telemune.bean.UserRequestData;
import com.telemune.component.DataQueueProcessor;
import com.telemune.config.RouterConfig;

import TlvLib.TLVAppInterface;

@Service
public class SocketService {

	private static final Logger logger = LogManager.getLogger(SocketService.class);

	@Autowired
	DataQueueProcessor dataQueueProcessor;

	private Socket socket;

	private String ip;
	private int port;

	private volatile boolean running = true;

	@Autowired
	private DataSenderService dataSenderService;

	@Autowired
	private RouterConfig routerConfig;
	@Autowired
	@Qualifier("taskExecutor")
	private Executor taskExecutor;

	@PostConstruct
	public void init() {
		this.ip = routerConfig.getIp();
		this.port = routerConfig.getPort();
		logger.info("Initialized Router IP: {} Port: {}", ip, port);
	}

	public Socket getSocket() {
		return socket;
	}

	public void startSocketCommunication() {
		logger.info("Starting socket communication to {}:{}", ip, port);

		taskExecutor.execute(() -> {
			while (running) {
				try {
					connectToServer();

					while (running) {
						if (isSocketInvalid()) {
							logger.warn("Socket disconnected. Attempting to reconnect...");
							closeSocket();
							sleepBeforeReconnect();
							break;
						}

						Thread.sleep(1000);
					}
				} catch (Exception e) {
					logger.error("Socket connection error: {}", e.getMessage(), e);
					sleepBeforeReconnect();
				}
			}
		});

	}

	private boolean isSocketInvalid() {
		return socket == null || socket.isClosed() || !socket.isConnected() || socket.isInputShutdown()
				|| socket.isOutputShutdown();
	}

	private void connectToServer() throws IOException {
		logger.info("Connecting to server: {}:{}", ip, port);
		socket = new Socket(ip, port);
		logger.info("Connected to server: {}:{}", socket.getInetAddress(), socket.getPort());
		new Thread(() -> handleClientSocket(socket), "DataReaderThread").start();
		try {
			TLVAppInterface tlvData = new TLVAppInterface();
			tlvData.setData(5, "HTTP");
			tlvData.encode();
			tlvData.send(socket);
		} catch (Exception e) {
			logger.error("Error sending TLV data: ", e);
		}

		new Thread(() -> dataSenderService.sendToClientLoop(), "DataSenderThread").start();
	}

	private void sleepBeforeReconnect() {
		try {
			logger.info("Waiting 5 seconds before reconnecting...");
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			logger.error("Reconnect sleep interrupted", e);
			Thread.currentThread().interrupt();
		}
	}

	private void closeSocket() {
		try {
			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
		} catch (IOException e) {
			logger.info("Error closing socket: {}", e.getMessage());
		}
	}

	public void handleClientSocket(Socket socket) {
		DataInputStream reader = null;
		try {
			 reader = new DataInputStream(socket.getInputStream());
		        logger.info("Ready to receive data from client: {}", socket);

			while (!socket.isClosed()) {
				byte[] dataBuf1 = new byte[4];

				if (reader.read(dataBuf1, 0, 4) == -1) {
					logger.info("Client closed connection.");
					socket.close();
					return;
				}
				int dataLen = ((dataBuf1[0] & 0xFF) << 24) | ((dataBuf1[1] & 0xFF) << 16) | ((dataBuf1[2] & 0xFF) << 8)
						| (dataBuf1[3] & 0xFF);

				if (dataLen <= 0) {
					Thread.sleep(10);
					continue;
				}

				byte[] dataBuf = new byte[dataLen];
				reader.readFully(dataBuf);

				TLVAppInterface tcpReq = new TLVAppInterface();
				ByteArrayInputStream inbuf = new ByteArrayInputStream(dataBuf);
				tcpReq.decode(inbuf, dataLen);

				processReceivedData(tcpReq);
			}
		} catch (IOException | InterruptedException e) {
			logger.info("Exception handling socket: ", e);
			Thread.currentThread().interrupt();
		}
		finally {
	        try {
	            if (reader != null) {
	            	reader.close();
	            	}
	            if (socket != null && !socket.isClosed()) { 
	            	socket.close();
	            }
	            logger.info("Socket and input stream closed successfully in finally block.");
	        } catch (IOException e) {
	            logger.warn("Error closing socket or input stream in finally block: {}", e.getMessage(), e);
	        }
	    }
	}


	private void processReceivedData(TLVAppInterface tcpReq) {
		logger.info("Inside processReceivedData() ==========   ");
		try {
			UserRequestData dataObject = new UserRequestData();

			logger.info("req " + tcpReq.getData(1) + "  " + tcpReq.getData(2) + "  " + tcpReq.getData(3) + "  "
					+ tcpReq.getData(4)+" "+ tcpReq.getData(10));

			dataObject.setUser_msisdn(tcpReq.getData(1));
//			logger.info("dataObject ==== msisdn ===========     " + dataObject.getUser_msisdn());
			if (GlobalObject.encript_decript_flag == 1) {
				dataObject.setUser_data(EncriptDecript.decript(tcpReq.getData(2)));
			} else {
				dataObject.setUser_data(tcpReq.getData(2));
			}
			dataObject.setShort_code(tcpReq.getData(2));
			dataObject.setDialog_id(Integer.parseInt(tcpReq.getData(4)));
			dataObject.setOp_code(Integer.parseInt(tcpReq.getData(3)));
			if (dataObject.getOp_code() == 7 || dataObject.getOp_code() == 1) {
				dataObject.setSessionId(tcpReq.getData(10));
			}

			dataQueueProcessor.processingRequest(dataObject);
			
	
		} catch (Exception e) {
			logger.error("Error processing received TLV data: ", e);
		}
	}

}
