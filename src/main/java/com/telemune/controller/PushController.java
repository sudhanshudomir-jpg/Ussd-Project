package com.telemune.controller;

import java.io.IOException;
import java.net.UnknownHostException;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telemune.bean.GlobalObject;
import com.telemune.rsponseBean.PushResponse;
import com.telemune.service.HandlePushRequest;


@RestController
@RequestMapping("/push")
public class PushController {

	private static final Logger logger = LoggerFactory.getLogger(PushController.class);

	@Autowired
	private HandlePushRequest handlePushRequest;

	@PostMapping
	public ResponseEntity<PushResponse> handlePush(@RequestBody String body, HttpServletRequest request)
			throws InterruptedException, UnknownHostException, IOException {
		if (GlobalObject.push_header_enable == 1) {
			logger.info("====Getting Request through Headers====");
			return this.handlePushRequest.handleByHeaders(request);
		} else {
			logger.info("====Getting Request through Body====");
			return this.handlePushRequest.handleByBody(body);
		}
	}
	
	  
}
