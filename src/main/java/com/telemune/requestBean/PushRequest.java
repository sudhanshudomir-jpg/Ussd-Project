package com.telemune.requestBean;

public class PushRequest {

	private String userName;
	private String password;
	private String dlId;
	private String data;
	private String msisdn;
	private String shortCode;
	private String opCode;

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public String getDlId() {
		return dlId;
	}

	public void setDlId(String dlId) {
		this.dlId = dlId;
	}

	public String getMsisdn() {
		return msisdn;
	}

	public void setMsisdn(String msisdn) {
		this.msisdn = msisdn;
	}

	public String getShortCode() {
		return shortCode;
	}

	public void setShortCode(String shortCode) {
		this.shortCode = shortCode;
	}

	public String getOpCode() {
		return opCode;
	}

	public void setOpCode(String opCode) {
		this.opCode = opCode;
	}

	public PushRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public PushRequest(String userName, String password, String data, String dlId, String msisdn, String shortCode,
			String opCode) {
		super();
		this.userName = userName;
		this.password = password;
		this.data = data;
		this.dlId = dlId;
		this.msisdn = msisdn;
		this.shortCode = shortCode;
		this.opCode = opCode;
	}

	@Override
	public String toString() {
		return "PushRequest [userName=" + userName + ", password=" + password + ", data=" + data + ", dlId=" + dlId
				+ ", msisdn=" + msisdn + ", shortCode=" + shortCode + ", opCode=" + opCode + "]";
	}

}
