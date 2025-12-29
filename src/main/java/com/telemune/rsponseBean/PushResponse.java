package com.telemune.rsponseBean;

public class PushResponse {

	private String contentType;
	private String validUser;
	private String sessionId;
	private String statusCode;

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getValidUser() {
		return validUser;
	}

	public void setValidUser(String validUser) {
		this.validUser = validUser;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public PushResponse() {
		super();
		// TODO Auto-generated constructor stub
	}

	public PushResponse(String contentType, String validUser, String sessionId, String statusCode) {
		super();
		this.contentType = contentType;
		this.validUser = validUser;
		this.sessionId = sessionId;
		this.statusCode = statusCode;
	}

	@Override
	public String toString() {
		return "PushResponse [contentType=" + contentType + ", validUser=" + validUser + ", sessionId=" + sessionId
				+ ", statusCode=" + statusCode + "]";
	}

}
