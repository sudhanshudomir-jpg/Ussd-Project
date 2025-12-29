package com.telemune.services.impl;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.telemune.bean.GlobalObject;
import com.telemune.bean.RequestDataStore;
import com.telemune.bean.UserRequestData;
import com.telemune.config.RouterConfig;
import com.telemune.repo.AdminUserRepository;
import com.telemune.requestBean.PushRequest;
import com.telemune.rsponseBean.PushResponse;
import com.telemune.service.ProcessServerService;

@Service
public class ProcessServerServiceImplements implements ProcessServerService{

	private static final Logger logger = LoggerFactory.getLogger(ProcessServerServiceImplements.class);
	private static final String INVALID = "-2";
	private static final String FAILURE_SESSION = "-1";

	@Autowired
	private RouterConfig routerConfig;

	@Autowired
	private AdminUserRepository adminUserRepository;

	@Autowired
	private SendRespService sendRespService;

	public PushResponse processRequest(PushRequest requestBody)
	        throws InterruptedException, UnknownHostException, IOException {

	    logger.info(">>> Received push request: {}", requestBody);

	    // Extract request fields
	    String userName  = requestBody.getUserName();
	    String password  = requestBody.getPassword();
	    String dlId      = requestBody.getDlId();
	    String data      = requestBody.getData();
	    String msisdn    = requestBody.getMsisdn();
	    String shortCode = requestBody.getShortCode();
	    String opCode    = requestBody.getOpCode();

	    // ---------- Validate Presence ----------
	    if (!validateInput(userName, "User Name") ||
	        !validateInput(password, "Password") ||
	        !validateInput(dlId, "Dialog ID")   ||
	        !validateInput(data, "Data")        ||
	        !validateInput(msisdn, "MSISDN")    ||
	        !validateInput(shortCode, "Short Code") ||
	        !validateInput(opCode, "OpCode")) 
	    {
	        logger.warn(">>> Missing or blank parameter(s) detected.");
	        return createErrorResponse(INVALID, FAILURE_SESSION, "Missing or invalid parameters.");
	    }

	    // ---------- 2 Validate Numeric Fields ----------
	    int dialogId;
	    int opCodeInt;

	    try {
	        dialogId = Integer.parseInt(dlId.trim());
	    } catch (NumberFormatException e) {
	        logger.error("Invalid Dialog ID: [{}]. Must be numeric.", dlId, e);
	        return createErrorResponse(INVALID, FAILURE_SESSION, "Dialog ID must be numeric.");
	    }

	    try {
	        opCodeInt = Integer.parseInt(opCode.trim());
	    } catch (NumberFormatException e) {
	        logger.error("Invalid OpCode: [{}]. Must be numeric.", opCode, e);
	        return createErrorResponse(INVALID, FAILURE_SESSION, "OpCode must be numeric.");
	    }

	    // ---------- 3 Authenticate User (if required) ----------
	    logger.info(">>> Validating user credentials...");
	    boolean isAuthenticated = checkAuthentication(userName, password); 
	    if (!isAuthenticated) {
	        logger.warn(">>> Authentication failed for user: {}", userName);
	        return createErrorResponse(INVALID, FAILURE_SESSION, "Authentication failed.");
	    }

	    logger.info(">>> User authenticated successfully.");

	    // ---------- 4️ Create Session ----------
	    // Example session: currentTime + last 4 digits of msisdn
	    String sessionId = System.currentTimeMillis() +
	            msisdn.substring(Math.max(0, msisdn.length() - 5), msisdn.length() - 1);

	    // ---------- 5 Build UserRequestData ----------
	    UserRequestData dataObj = new UserRequestData();
	    dataObj.op_code      = opCodeInt;
	    dataObj.user_data    = data;
	    dataObj.user_msisdn  = msisdn;
	    dataObj.dialog_id    = dialogId;
	    dataObj.short_code   = shortCode;
	    dataObj.isPush       = true;
	    dataObj.sessionId    = sessionId;

	    logger.debug(">>> Constructed UserRequestData: {}", dataObj);

	    // ---------- 6 Build RequestDataStore ----------
	    RequestDataStore req = new RequestDataStore();
	    req.user_msisdn = msisdn;
	    req.dialog_id   = dialogId;
	    req.sessionId   = sessionId;
	    req.isPush      = true;
	    req.short_code  = shortCode;

	    // Save to GlobalObject
	    GlobalObject.pushReq.put(sessionId, req);
	    logger.info(">>> Added to GlobalObject.pushReq with sessionId [{}]", sessionId);

	    // ---------- 7️ Add to Queue ----------
	    try {
	        GlobalObject.datasendque.put(dataObj);
	        logger.info(">>> Added to datasendque. Current size: {}", GlobalObject.datasendque.size());
	    } catch (Exception e) {
	        logger.error(">>> Failed to add request to queue.", e);
	        return createErrorResponse(INVALID, FAILURE_SESSION, "Failed to queue request.");
	    }

	    // ---------- 8️ Success ----------
	    return createSuccessResponse("0", sessionId);
	}


	private void initializeSocketIfNeeded() throws IOException {
		if (sendRespService.getSocket() == null) {
			String ip = routerConfig.getIp();
			int port = routerConfig.getPort();
			logger.info(">>> Initializing socket to IP: {}, Port: {}", ip, port);
			Socket socket = new Socket(ip, port);
			sendRespService.init(socket);
		}
	}

	private boolean validateInput(String input, String fieldName) {
		if (input == null || input.trim().isEmpty()) {
			logger.warn(">>> {} is missing or empty", fieldName);
			return false;
		}
		return true;
	}

	private boolean checkAuthentication(String userName, String password) {
		try {
			Integer count = adminUserRepository.findByUserNameAndPasswordPull(userName, password);
			boolean success = Optional.ofNullable(count).orElse(0) > 0;
			logger.debug(">>> Authentication count: {}", count);
			return success;
		} catch (Exception e) {
			logger.error(">>> Exception while checking authentication for user: {}", userName, e);
			return false;
		}
	}

	private PushResponse createErrorResponse(String validUser, String sessionId, String message) {
		logger.info(">>> Returning error response: {}", message);
		PushResponse response = new PushResponse();
		response.setContentType("application/json");
		response.setValidUser(validUser);
		response.setSessionId(sessionId);
		response.setStatusCode("200");
		return response;
	}

	private PushResponse createSuccessResponse(String validUser, String sessionId) {
		logger.info(">>> Returning success response for sessionId: {}", sessionId);
		PushResponse response = new PushResponse();
		response.setContentType("application/json");
		response.setValidUser(validUser);
		response.setSessionId(sessionId);
		response.setStatusCode("200");
		return response;
	}
}
