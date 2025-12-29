package com.telemune.service;

import java.io.IOException;
import java.net.UnknownHostException;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;

import com.telemune.rsponseBean.PushResponse;

public interface HandlePushRequest {

	public ResponseEntity<PushResponse> handleByBody(String body)throws InterruptedException, UnknownHostException, IOException;
	public ResponseEntity<PushResponse> handleByHeaders(HttpServletRequest request)throws InterruptedException, UnknownHostException, IOException;
	
}
