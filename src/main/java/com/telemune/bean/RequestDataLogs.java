package com.telemune.bean;

public class RequestDataLogs {

	private String msisdn;
	private String dialogId;
	private String opCode;
	private String sessionId;
	private String shortcode;

	public RequestDataLogs() {
		super();
	}

	public RequestDataLogs(String msisdn, String dialogId, String opCode, String sessionId, String shortcode) {
		super();
		this.msisdn = msisdn;
		this.dialogId = dialogId;
		this.opCode = opCode;
		this.sessionId = sessionId;
		this.shortcode = shortcode;
	}

	public String getMsisdn() {
		return msisdn;
	}

	public void setMsisdn(String msisdn) {
		this.msisdn = msisdn;
	}

	public String getDialogId() {
		return dialogId;
	}

	public void setDialogId(String dialogId) {
		this.dialogId = dialogId;
	}

	public String getOpCode() {
		return opCode;
	}

	public void setOpCode(String opCode) {
		this.opCode = opCode;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getShortcode() {
		return shortcode;
	}

	public void setShortcode(String shortcode) {
		this.shortcode = shortcode;
	}

	@Override
	public String toString() {
		return "msisdn=" + msisdn +
			   ", dialogId=" + dialogId +
			   ", opCode=" + opCode +
			   //", sessionId=" + sessionId +
			   ", shortcode=" + shortcode;
	}
}
