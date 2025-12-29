package com.telemune.bean;

public class SessionLogBean {

	private String msisdn;
	private String dialogId;
	private String shortCode;
	private String sessionInputs;
	private String startTime;
	private String endTime;
	private int httpStatusCode;
	
	
	
	public SessionLogBean(String msisdn, String dialogId, String shortCode, String sessionInputs, String startTime,String endTime,int httpStatusCode) {

		this.msisdn = msisdn;
		this.dialogId = dialogId;
		this.shortCode = shortCode;
		this.sessionInputs = sessionInputs;
		this.startTime = startTime;
		this.endTime=endTime;
		this.httpStatusCode= httpStatusCode;
	}
	
	
	public int getHttpStatusCode() {
		return httpStatusCode;
	}


	public void setHttpStatusCode(int httpStatusCode) {
		this.httpStatusCode = httpStatusCode;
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
	public String getShortCode() {
		return shortCode;
	}
	public void setShortCode(String shortCode) {
		this.shortCode = shortCode;
	}
	public String getSessionInputs() {
		return sessionInputs;
	}
	public void setSessionInputs(String sessionInputs) {
		this.sessionInputs = sessionInputs;
	}
	public String getStartTime() {
		return startTime;
	}
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	public String getEndTime() {
		return endTime;
	}
	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}
	@Override
	public String toString() {
		return "" + msisdn + "," + dialogId + "," + shortCode +","+httpStatusCode
				+ ",[" + "NA" + "]," + startTime + "," + endTime + "";
	}
	
	
	
	
	
}
