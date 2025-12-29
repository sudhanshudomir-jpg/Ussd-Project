package com.telemune.rsponseBean;

public class PullResponse {

	private String responseData;
	private String requestType;

	public String getResponseData() {
		return responseData;
	}

	public void setResponseData(String responseData) {
		this.responseData = responseData;
	}

	public String getRequestType() {
		return requestType;
	}

	public void setRequestType(String requestType) {
		this.requestType = requestType;
	}

	public PullResponse() {
		super();
		// TODO Auto-generated constructor stub
	}

	public PullResponse(String responseData, String requestType) {
		super();
		this.responseData = responseData;
		this.requestType = requestType;
	}

	@Override
	public String toString() {
		return "PullResponse [responseData=" + responseData + ", requestType=" + requestType + "]";
	}

}
