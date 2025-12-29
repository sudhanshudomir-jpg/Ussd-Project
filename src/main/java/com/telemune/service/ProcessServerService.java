package com.telemune.service;

import java.io.IOException;
import java.net.UnknownHostException;

import com.telemune.requestBean.PushRequest;
import com.telemune.rsponseBean.PushResponse;

public interface ProcessServerService {
	public PushResponse processRequest(PushRequest requestBody)
			throws InterruptedException, UnknownHostException, IOException;
}
