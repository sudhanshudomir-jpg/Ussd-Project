package com.telemune.service;

import java.io.IOException;

import com.telemune.requestBean.PushRequest;

public interface MyHandlerService {

	public void handlePushRequest(PushRequest pushRequest) throws IOException;

	public void getRequestByRequestHeaders(PushRequest pushRequest);

	public void getRequestByRequestBody(PushRequest pushRequest);

}
