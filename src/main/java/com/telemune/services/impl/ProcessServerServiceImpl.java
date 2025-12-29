package com.telemune.services.impl;

import java.util.Map;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.telemune.bean.GlobalObject;

import com.telemune.repo.AdminUserRepository;

import com.telemune.requestBean.PushRequest;

import com.telemune.rsponseBean.PushResponse;

@Service
public class ProcessServerServiceImpl {

	private static final Logger logger = LoggerFactory.getLogger(ProcessServerServiceImpl.class);

	@Autowired
	private AdminUserRepository adminUserRepository;

	public PushRequest initilize(String userName, String password, String dlId, String data, String msisdn,
			String shortCode, String opCode) {
		logger.info("=========== Inside ProcessServerServiceImpl Initialization =======");
		logger.info("userName: {}, password: {}, dlId: {}, data: {}, msisdn: {}, shortCode: {}, opCode: {}", userName,
				password, dlId, data, msisdn, shortCode, opCode);
		PushRequest requestBody = new PushRequest();
		requestBody.setUserName(userName);
		requestBody.setPassword(password);
		requestBody.setDlId(dlId);
		requestBody.setData(data);
		requestBody.setMsisdn(msisdn);
		requestBody.setShortCode(shortCode);
		requestBody.setOpCode(opCode);
		return requestBody;
	}

	public PushResponse handlePushRequest(Map<String, String> headers, PushRequest requestBody) {
		logger.info("Inside push request handleRequest =========   " + requestBody);
		if (GlobalObject.push_header_enable == 1) {
			logger.info("==== Getting Request through Headers ====");
			return handleRequestByHeaders(headers);
		} else {
			logger.info("==== Getting Request through Body ====");
			return handleRequestByBody(requestBody);
		}
	}

	private PushResponse handleRequestByBody(PushRequest requestBody) {
		logger.info("Inside handleRequestByBody =================   " + requestBody);
		if (requestBody == null || requestBody.getUserName().isEmpty() || requestBody.getPassword().isEmpty()) {
			logger.warn("Invalid request body or missing credentials");
			return new PushResponse("application/json", "0", "null", "400");
		}
		logger.info("Request Body: {}", requestBody);
		PushRequest initRequest = initilize(requestBody.getUserName(), requestBody.getPassword(), requestBody.getDlId(),
				requestBody.getData(), requestBody.getMsisdn(), requestBody.getShortCode(), requestBody.getOpCode());
		logger.info("Calling start method and waiting for response");
		PushResponse response;
		try {
			logger.info("Inside Try Block ================    ");
			response = CompletableFuture.supplyAsync(() -> start(initRequest)).get();
		} catch (Exception e) {
			logger.error("Error in async call", e);
			return new PushResponse("application/json", "0", "null", "500");
		}
		logger.info("Response: {}", response);
		return response;

	}

	private PushResponse handleRequestByHeaders(Map<String, String> headers) {
		logger.info("Inside handleRequestByHeaders()  ==========   " + headers);
		String userName = headers.getOrDefault("USERNAME", "");
		String password = headers.getOrDefault("PASSWORD", "");
		String dlId = headers.getOrDefault("DLID", "");
		String data = headers.getOrDefault("DATA", "");
		String msisdn = headers.getOrDefault("MSISDN", "");
		String shortCode = headers.getOrDefault("SHORTCODE", "");
		String opCode = headers.getOrDefault("OPCODE", "");
		logger.info("Received Headers: {}", headers);
		if (userName.isEmpty() || password.isEmpty()) {
			logger.warn("Invalid Username or Password: Username [{}] Password [{}]", userName, password);
			return new PushResponse("application/json", "0", "null", "401");
		}
		PushRequest initRequest = initilize(userName, password, dlId, data, msisdn, shortCode, opCode);
		logger.info("Calling start method asynchronously ====  " + initRequest);
		CompletableFuture<PushResponse> completableFuture = CompletableFuture.supplyAsync(() -> start(initRequest));
		logger.info("futureResponse ===========   " + completableFuture);
		try {
			return completableFuture.get(); // Wait for completion
		} catch (Exception e) {
			logger.error("Error executing async request", e);
			return new PushResponse("application/json", "0", "null", "500");
		}
	}

	public PushResponse start(PushRequest requestBody) {
		logger.info("========= Inside start method =======");
		return handleRequest(requestBody);
	}

	public PushResponse handleRequest(PushRequest requestBody) {
		logger.info("========= Inside handleRequest =======    ");
		logger.info("Received request: {}", requestBody);
		boolean validEntry = validateRequest(requestBody);
		logger.info("validEntry: {}", validEntry);
		boolean authFlag = validEntry && checkAuthentication(requestBody.getUserName(), requestBody.getPassword());
		logger.info("authFlag: {}", authFlag);
		String sessionId = "-1";
		String validUser = "-2";
		if (authFlag) {
			validUser = "0";
			sessionId = generateSessionId(requestBody.getMsisdn());
		}
		if (GlobalObject.push_header_enable == 1) {
			PushResponse responseBody = new PushResponse("text/plain", validUser, sessionId, "200");
			logger.info("Response if block : {}", responseBody);
			return responseBody;
		} else {
			PushResponse responseBody = new PushResponse("application/json", validUser, sessionId, "200");
			logger.info("Response: {}", responseBody);
			logger.info("=====================");
			return responseBody;
		}
	}

	private boolean validateRequest(PushRequest requestBody) {
		logger.info("Inside validateRequest: {}", requestBody);
		return requestBody.getUserName() != null && !requestBody.getUserName().trim().isEmpty()
				&& requestBody.getPassword() != null && !requestBody.getPassword().trim().isEmpty()
				&& requestBody.getDlId() != null && !requestBody.getDlId().trim().isEmpty()
				&& requestBody.getData() != null && !requestBody.getData().trim().isEmpty()
				&& requestBody.getMsisdn() != null && !requestBody.getMsisdn().trim().isEmpty()
				&& requestBody.getShortCode() != null && !requestBody.getShortCode().trim().isEmpty()
				&& requestBody.getOpCode() != null && !requestBody.getOpCode().trim().isEmpty();
	}

	private boolean checkAuthentication(String userName, String password) {
		logger.info("Inside checkAuthentication======  userName === " + userName + " ,and password ===   " + password);
		Integer userCount = adminUserRepository.findByUserNameAndPasswordPull(userName, password);
		logger.info("userCount =========   " + userCount);
		return userCount != null && userCount > 0;
	}

	private String generateSessionId(String msisdn) {
		return System.currentTimeMillis() + msisdn.substring(msisdn.length() - 4);
	}

}
