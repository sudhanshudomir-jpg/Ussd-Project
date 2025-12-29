package com.telemune.services.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.telemune.bean.EncriptDecript;
import com.telemune.bean.GlobalObject;
import com.telemune.bean.UserRequestData;

import TlvLib.TLVAppInterface;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;



/**
 * SendRespService is responsible for polling UserRequestData from the global response queue,
 * encoding it using TLV, and sending it over the response socket.
 *
 * It also handles logging, error reporting, and gracefully shuts down the socket on exceptions.
 * 
 * This service is run asynchronously using Spring's @Async mechanism.
 */

@Service
public class SendRespService {

	private static final Logger logger = LogManager.getLogger(SendRespService.class);

	private Socket socket;
	private DataOutputStream streamSendData;
	private static volatile boolean isRunning = true;


	// Getter for socket
	public Socket getSocket() {
		return socket;
	}

	// Setter for socket if needed
	public void setSocket(Socket socket) {
		this.socket = socket;
	}

	public void init(Socket socket) {
		this.socket = socket;
		if (socket != null) {
			logger.info(
					"SendRespService initialized with socket: remoteAddress={}, remotePort={}, localAddress={}, localPort={}",
					socket.getInetAddress(), socket.getPort(), socket.getLocalAddress(), socket.getLocalPort());
		} else {
			logger.warn("SendRespService initialized with null socket");
		}
	}


/**
 * Starts the response sending loop. Continuously polls the response queue for UserRequestData,
 * prepares TLV packets, sends them over the response socket, and handles session cleanup.
 * 
 * The loop continues until `isRunning` is set to false.
 */

	@Async
 	public void sendToClient() {
    if (socket == null) {
        logger.error("Socket is not initialized, cannot send data");
        return;
    }

    logger.info("Preparing data from queue to send...");

    try {
        while (isRunning) {
            if (GlobalObject.datasendque.isEmpty()) {
                handleEmptyQueue();
            } else {
                UserRequestData dataElement = GlobalObject.datasendque.take();

                if (dataElement == null) {
                    logger.info("Polled data element was null, continuing...");
                    continue;
                }

                logDataElement(dataElement);

                byte[] packetBytes = prepareTLVPacket(dataElement);

                sendPacket(packetBytes);
            }
        }
    } catch (InterruptedException e) {
    Thread.currentThread().interrupt(); // <- this is mandatory
    logger.warn("Thread was interrupted: {}", e.getMessage(), e);
} catch (Exception e) {
    logger.error("Exception in sendToClient: {}", e.getMessage(), e);
} finally {
        cleanupResources();
    }
}


/**
 * Handles the case when no data is available in the response queue.
 * Sleeps the thread for a short duration to avoid busy waiting.
 */
private void handleEmptyQueue() throws InterruptedException {
    logger.info("Send queue is empty, sleeping for 10ms");
     Thread.sleep(10);
    if (socket.isClosed()) {
        logger.info("Socket closed, stopping sender");
        throw new InterruptedException("Socket closed");
    }
}

/**
 * Logs all major fields of the UserRequestData object to assist with debugging and tracking.
 *
 * @param data The UserRequestData polled from the queue.
 */

private void logDataElement(UserRequestData data) {
    logger.info("==== Starting MSISDN session: {} ====", data.user_msisdn); 
	logger.info("Polled data from queue - DIALOG ID: {}", data.dialog_id);
    logger.info("MSISDN: {}", data.user_msisdn);
    logger.info("User Data (raw): {}", data.user_data);
    logger.info("Opcode: {}", data.op_code);
    logger.info("Short Code: {}", data.short_code);
    logger.info("Session ID: {}", data.sessionId);
    logger.info("Error Code: {}", data.errCode);
    logger.info("Is Push: {}", data.isPush);
	logger.info("==== Ending MSISDN session: {} ====", data.user_msisdn); 
}

/**
 * Encodes the UserRequestData into TLV format using TLVAppInterface.
 *
 * @param data The data object to be encoded.
 * @return A byte array representing the TLV-encoded response.
 */


private byte[] prepareTLVPacket(UserRequestData data){
    TLVAppInterface sendRequest = new TLVAppInterface();
    ByteArrayOutputStream sendBuf = new ByteArrayOutputStream();

    sendRequest.setData(1, data.user_msisdn);

    if (GlobalObject.encript_decript_flag == 1) {
        logger.debug("Encrypting user data...");
        String encrypted = EncriptDecript.encript(data.user_data);
        sendRequest.setData(2, encrypted);
    } else {
        sendRequest.setData(2, data.user_data);
    }

    sendRequest.setData(3, data.op_code);
    sendRequest.setData(4, data.dialog_id);
    sendRequest.setData(8, data.short_code);
    sendRequest.setData(10, data.sessionId);
    sendRequest.setData(14, data.errCode);
    sendRequest.setData(11, data.isPush ? 1 : 0);

    sendRequest.encode(sendBuf);
    return sendBuf.toByteArray();
}


/**
 * Sends the TLV packet through the response socket's output stream.
 *
 * @param packet TLV-encoded byte array to send.
 * @throws IOException if socket output stream fails.
 */

private void sendPacket(byte[] packetBytes) {
    try {
        streamSendData = new DataOutputStream(socket.getOutputStream());

        byte[] len = new byte[4];
        int lenVal = packetBytes.length;
        len[3] = (byte) lenVal;
        len[2] = (byte) (lenVal >> 8);
        len[1] = (byte) (lenVal >> 16);
        len[0] = (byte) (lenVal >> 24);

        streamSendData.write(len);
        streamSendData.write(packetBytes);

        logger.info("Successfully sent TLV data ({} bytes)", lenVal);
    } catch (Exception e) {
        logger.error("Exception while sending TLV packet: {}", e.getMessage(), e);
    }
}

/**
 * Closes the response socket in case of shutdown or fatal errors.
 * Logs any exceptions during cleanup.
 */

private void cleanupResources() {
    try {
        if (streamSendData != null) {
            streamSendData.close();
            logger.info("streamSendData closed successfully.");
        }

        if (socket != null && !socket.isClosed()) {
            socket.close();
            logger.info("Socket closed cleanly in finally block.");
        }
    } catch (IOException e) {
        logger.warn("Exception during cleanup: {}", e.getMessage(), e);
    }
}


	/**
    * Stops the background response processing loop by setting the isRunning flag to false.
    */
	public static void stopProcessing() {
    isRunning = false;
}
}
