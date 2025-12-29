package com.telemune.requestBean;

public class PullRequest {

	private String requestType;
	private String dialogId;
	private String msisdn;
	private String requestData;
	private String sessionId;
	private String connection;

	public String getRequestType() {
		return requestType;
	}

	public void setRequestType(String requestType) {
		this.requestType = requestType;
	}

	public String getDialogId() {
		return dialogId;
	}

	public void setDialogId(String dialogId) {
		this.dialogId = dialogId;
	}

	public String getMsisdn() {
		return msisdn;
	}

	public void setMsisdn(String msisdn) {
		this.msisdn = msisdn;
	}

	public String getRequestData() {
		return requestData;
	}

	public void setRequestData(String requestData) {
		this.requestData = requestData;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getConnection() {
		return connection;
	}

	public void setConnection(String connection) {
		this.connection = connection;
	}

	public PullRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public PullRequest(String requestType, String dialogId, String msisdn, String requestData, String sessionId,
			String connection) {
		super();
		this.requestType = requestType;
		this.dialogId = dialogId;
		this.msisdn = msisdn;
		this.requestData = requestData;
		this.sessionId = sessionId;
		this.connection = connection;
	}

	@Override
	public String toString() {
		return "PullRequest [requestType=" + requestType + ", dialogId=" + dialogId + ", msisdn=" + msisdn
				+ ", requestData=" + requestData + ", sessionId=" + sessionId + ", connection=" + connection + "]";
	}

}
