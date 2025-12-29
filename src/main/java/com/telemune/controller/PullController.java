package com.telemune.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telemune.bean.UserRequestData;
import com.telemune.component.DataQueueProcessor;
import com.telemune.rsponseBean.PullResponse;
import com.telemune.services.impl.SocketService;

@RestController
@CrossOrigin(origins = "*", maxAge = 3600)
@RequestMapping("/HttpInterfaceSpring")
public class PullController {

	private static final Logger logger = LoggerFactory.getLogger(PullController.class);


	
	@Autowired
	public SocketService socketService;
	
//	@Autowired
//	private DataQueueProcessor  processRequestService;

	@PostMapping("/pullRequest")
	public PullResponse pullRequest(@RequestBody UserRequestData pullRequest) {
		logger.info("Inside pullRequest() ================  ");
		PullResponse pullResp = new PullResponse();
		try {
//			pullResp = processRequestService.processingRequest(pullRequest);
			logger.info("pullResp ================   " + pullResp);

		} catch (Exception e) {
			logger.error("Exception Occure Inside PullRequest() Controller===================== " + e.getMessage());
		}

		return pullResp;

	}

}
