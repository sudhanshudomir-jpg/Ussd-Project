//package com.telemune.serviceImpl;
//
//import java.io.IOException;
//import java.net.UnknownHostException;
//import java.util.Enumeration;
//
//import javax.servlet.http.HttpServletRequest;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//
//import com.google.gson.Gson;
//import com.telemune.requestBean.PushRequest;
//
//public class HandlePushRequest {
//	
//	private static final Logger logger = LoggerFactory.getLogger(HandlePushRequest.class);
//
//	
//	@Autowired
//	private ProcessServerService processServer;
//	
//	public ResponseEntity<String> handleByBody(String body)
//			throws InterruptedException, UnknownHostException, IOException {
//		logger.info("Request Body is || {}", body);
//		Gson gson = new Gson();
//		PushRequest requestBody = gson.fromJson(body, PushRequest.class);
//
//		if (!(requestBody.getUserName().isEmpty()) && !(requestBody.getPassword().isEmpty())) {
//			logger.info("Inside Check Authentication Response");
//
//			// Call to service layer (you may want to handle asynchronously)
//			this.processServer.processRequest(requestBody);
//
//			return ResponseEntity.ok("Request is being processed.");
//		} else {
//			logger.warn("Invalid User Name Password UserNmae [{}] Password [{}]", requestBody.getUserName(),
//					requestBody.getPassword());
//			return ResponseEntity.badRequest().body("Invalid username/password");
//		}
//	}
//
//	public ResponseEntity<String> handleByHeaders(HttpServletRequest request)
//			throws InterruptedException, UnknownHostException, IOException {
//		String userName = "", password = "", data = "", dlId = "", msisdn = "", shortCode = "", opCode = "";
//
//		Enumeration<String> headerNames = request.getHeaderNames();
//		while (headerNames.hasMoreElements()) {
//			String key = headerNames.nextElement();
//			String value = request.getHeader(key);
//
//			logger.info("Header Key [{}] Value [{}]", key, value);
//			switch (key.toUpperCase()) {
//			case "USERNAME":
//				userName = value;
//				break;
//			case "PASSWORD":
//				password = value;
//				break;
//			case "DLID":
//				dlId = value;
//				break;
//			case "DATA":
//				data = value;
//				break;
//			case "MSISDN":
//				msisdn = value;
//				break;
//			case "SHORTCODE":
//				shortCode = value;
//				break;
//			case "OPCODE":
//				opCode = value;
//				break;
//			}
//		}
//
//		logger.info("UserNmae [{}] Password [{}] DLID [{}] DATA [{}] MSISDN [{}] SHORTCODE [{}] OPCODE [{}]", userName,
//				password, dlId, data, msisdn, shortCode, opCode);
//
//		if (!userName.isEmpty() && !password.isEmpty()) {
//
//			PushRequest pushRequest = new PushRequest(userName, password, dlId, data, msisdn, shortCode, opCode);
//			this.processServer.processRequest(pushRequest);
//			return ResponseEntity.ok("Header-based request processed");
//		} else {
//			return ResponseEntity.badRequest().body("Invalid username/password in headers");
//		}
//	}
//}

package com.telemune.services.impl;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.telemune.requestBean.PushRequest;
import com.telemune.rsponseBean.PushResponse;
import com.telemune.service.HandlePushRequest;
import com.telemune.service.ProcessServerService;

@Service
public class HandlePushRequestImpl implements HandlePushRequest {

	private static final Logger logger = LoggerFactory.getLogger(HandlePushRequestImpl.class);

	@Autowired
	private ProcessServerService processServer;

	private final Gson gson = new Gson();

	public ResponseEntity<PushResponse> handleByBody(String body)
			throws InterruptedException, UnknownHostException, IOException {

		logger.info("Received request body: {}", body);

		try {
			PushRequest requestBody = gson.fromJson(body, PushRequest.class);

			if (isNotBlank(requestBody.getUserName()) && isNotBlank(requestBody.getPassword())) {
				logger.info("Authenticating user: {}", requestBody.getUserName());
				PushResponse response = processServer.processRequest(requestBody);
				return ResponseEntity.ok(response);
			} else {
				logger.warn("Invalid credentials. Username: [{}], Password: [{}]",
						Optional.ofNullable(requestBody.getUserName()).orElse("null"),
						Optional.ofNullable(requestBody.getPassword()).orElse("null"));

				PushResponse errorResponse = new PushResponse();
				errorResponse.setContentType("application/json");
				errorResponse.setValidUser("-2");
				errorResponse.setSessionId("-1");
				errorResponse.setStatusCode("400"); // Bad request

				return ResponseEntity.badRequest().body(errorResponse);
			}

		} catch (Exception ex) {
			logger.error("Exception while processing request: {}", ex.getMessage(), ex);

			PushResponse errorResponse = new PushResponse();
			errorResponse.setContentType("application/json");
			errorResponse.setValidUser("-2");
			errorResponse.setSessionId("-1");
			errorResponse.setStatusCode("500");

			return ResponseEntity.status(500).body(errorResponse);
		}
	}

	// ---------- PushController.java ----------
	public ResponseEntity<PushResponse> handleByHeaders(HttpServletRequest request)
			throws InterruptedException, UnknownHostException, IOException {

		Map<String, String> headerMap = Collections.list(request.getHeaderNames()).stream()
				.collect(Collectors.toMap(String::toUpperCase, request::getHeader));

		headerMap.forEach((k, v) -> logger.debug("Received header: [{}] = [{}]", k, v));

		String userName = headerMap.getOrDefault("USERNAME", "");
		String password = headerMap.getOrDefault("PASSWORD", "");
		String dlId = headerMap.getOrDefault("DLID", "");
		String data = headerMap.getOrDefault("DATA", "");

		// added by sudhanshu on 28 may 2024 to decode data

		if (data != null && !data.isEmpty()) {
			try {
				// Actual Base64 string = data
				String decodedData = new String(Base64.getDecoder().decode(data), "UTF-8");

				logger.info("Decoded DATA: [{}]", decodedData);

				data = decodedData; // overwrite original
			} catch (Exception e) {
				logger.info(" This is normal DATA header. Raw DATA: {}", data);
			}
		}

		String msisdn = headerMap.getOrDefault("MSISDN", "");
		String shortCode = headerMap.getOrDefault("SHORTCODE", "");
		String opCode = headerMap.getOrDefault("OPCODE", "");

		logger.info(
				"Parsed headers - Username: [{}], Password: [{}], DLID: [{}], DATA: [{}], MSISDN: [{}], SHORTCODE: [{}], OPCODE: [{}]",
				userName, password, dlId, data, msisdn, shortCode, opCode);

		if (isNotBlank(userName) && isNotBlank(password)) {
			// Use constructor with correct order
			PushRequest pushRequest = new PushRequest(userName, password, data, dlId, msisdn, shortCode, opCode);

			PushResponse response = processServer.processRequest(pushRequest);
			return ResponseEntity.ok(response);
		} else {
			logger.warn("Missing required authentication headers. Username: [{}], Password: [{}]", userName, password);

			PushResponse errorResponse = new PushResponse();
			errorResponse.setContentType("application/json");
			errorResponse.setValidUser("-2");
			errorResponse.setSessionId("-1");
			errorResponse.setStatusCode("400");

			return ResponseEntity.badRequest().body(errorResponse);
		}
	}

	private boolean isNotBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}
}