package com.telemune.bean;

//@Component
//@Scope("prototype")
public class UserRequestData {

	public UserRequestData(UserRequestData other) {
		this.sessionId = other.sessionId;
		this.user_msisdn = other.user_msisdn;
		this.user_data = other.user_data;
		this.op_code = other.op_code;
		this.errCode = other.errCode;
		this.dialog_id = other.dialog_id;
	}

	public int req_id = -1;
	public int op_code = -1;
	public String user_data = "";
	public int errCode = -1;
	public String user_msisdn = "";
	public int dialog_id = -1;
	public String short_code = "";
	public String sessionId = "";
	public boolean isPush = false;
	private int http_read_timeout = GlobalObject.HTTP_READ_TIMEOUT; //

	public int statusCode;

	public String userInputs = "";

	public String getUserInputs() {
		return userInputs;
	}

	public void setUserInputs(String userInputs) {
		this.userInputs = this.userInputs + "," + userInputs;
	}

	public int getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	public boolean encrypted;

	public boolean isEncrypted() {
		return encrypted;
	}

	public void setEncrypted(boolean encrypted) {
		this.encrypted = encrypted;
	}

	public int getReq_id() {
		return req_id;
	}

	public int getHttp_read_timeout() {
		return http_read_timeout;
	}

	public void setHttp_read_timeout(int http_read_timeout) {
		this.http_read_timeout = http_read_timeout;
	}

	public void setReq_id(int req_id) {
		this.req_id = req_id;
	}

	public int getOp_code() {
		return op_code;
	}

	public void setOp_code(int op_code) {
		this.op_code = op_code;
	}

	public String getUser_data() {
		return user_data;
	}

	public void setUser_data(String user_data) {
		this.user_data = user_data;
	}

	public int getErrCode() {
		return errCode;
	}

	public void setErrCode(int errCode) {
		this.errCode = errCode;
	}

	public String getUser_msisdn() {
		return user_msisdn;
	}

	public void setUser_msisdn(String user_msisdn) {
		this.user_msisdn = user_msisdn;
	}

	public int getDialog_id() {
		return dialog_id;
	}

	public void setDialog_id(int dialog_id) {
		this.dialog_id = dialog_id;
	}

	public String getShort_code() {
		return short_code;
	}

	public void setShort_code(String short_code) {
		this.short_code = short_code;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public boolean isPush() {
		return isPush;
	}

	public void setPush(boolean isPush) {
		this.isPush = isPush;
	}

	public UserRequestData() {
		super();
	}

	public UserRequestData(int req_id, int op_code, String user_data, int errCode, String user_msisdn, int dialog_id,
			String short_code, String sessionId, boolean isPush, int statusCode, String userInputs, boolean encrypted) {
		super();
		this.req_id = req_id;
		this.op_code = op_code;
		this.user_data = user_data;
		this.errCode = errCode;
		this.user_msisdn = user_msisdn;
		this.dialog_id = dialog_id;
		this.short_code = short_code;
		this.sessionId = sessionId;
		this.isPush = isPush;
		this.statusCode = statusCode;
		this.userInputs = userInputs;
		this.encrypted = encrypted;
	}

	@Override
	public String toString() {
		return "UserRequestData [req_id=" + req_id + ", op_code=" + op_code + ", user_data=" + user_data + ", errCode="
				+ errCode + ", user_msisdn=" + user_msisdn + ", dialog_id=" + dialog_id + ", short_code=" + short_code
				+ ", sessionId=" + sessionId + ", isPush=" + isPush + ", statusCode=" + statusCode + ", userInputs="
				+ userInputs + ", encrypted=" + encrypted + "]";
	}

}
