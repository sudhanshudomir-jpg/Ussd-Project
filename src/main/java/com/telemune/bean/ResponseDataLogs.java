package com.telemune.bean;

public class ResponseDataLogs {

	private String status;
	private String respData;
	private String reqType;
	private String contentType;
	private String date;

	public ResponseDataLogs() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ResponseDataLogs(String status, String respData, String reqType, String contentType, String date) {
		super();
		this.status = status;
		this.respData = respData;
		this.reqType = reqType;
		this.contentType = contentType;
		this.date = date;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRespData() {
		return respData;
	}

	public void setRespData(String respData) {
		this.respData = respData;
	}

	public String getReqType() {
		return reqType;
	}

	public void setReqType(String reqType) {
		this.reqType = reqType;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	@Override
	public String toString() {
	    return "status=" + status
	         + ",respData=" + respData
	         + ",reqType=" + reqType
	         + ",date=" + date;
	}


}
