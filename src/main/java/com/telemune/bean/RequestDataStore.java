package com.telemune.bean;

import org.springframework.stereotype.Component;

@Component
public class RequestDataStore {

	public String user_msisdn = "";
	public long dialog_id = -1;
	public String cnccode = "";
	public String url = "";
	public String sessionId = "";
	public String short_code = "";
	public int http_read_timeout = -1;
	public boolean isPush = false;

	public String userInputs = "";

	public String getUserInputs() {
		return userInputs;
	}

	public void setUserInputs(String userInputs) {
		this.userInputs = this.userInputs + "," + userInputs;
	}

	public String getUser_msisdn() {
		return user_msisdn;
	}

	public void setUser_msisdn(String user_msisdn) {
		this.user_msisdn = user_msisdn;
	}

	public long getDialog_id() {
		return dialog_id;
	}

	public void setDialog_id(long dialog_id) {
		this.dialog_id = dialog_id;
	}

	public String getCnccode() {
		return cnccode;
	}

	public void setCnccode(String cnccode) {
		this.cnccode = cnccode;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getShort_code() {
		return short_code;
	}

	public void setShort_code(String short_code) {
		this.short_code = short_code;
	}

	public int getHttp_read_timeout() {
		return http_read_timeout;
	}

	public void setHttp_read_timeout(int http_read_timeout) {
		this.http_read_timeout = http_read_timeout;
	}

	public boolean isPush() {
		return isPush;
	}

	public void setPush(boolean isPush) {
		this.isPush = isPush;
	}

	public RequestDataStore() {
		super();
		// TODO Auto-generated constructor stub
	}

	public RequestDataStore(String user_msisdn, long dialog_id, String cnccode, String url, String sessionId,
			String short_code, int http_read_timeout, boolean isPush) {
		super();
		this.user_msisdn = user_msisdn;
		this.dialog_id = dialog_id;
		this.cnccode = cnccode;
		this.url = url;
		this.sessionId = sessionId;
		this.short_code = short_code;
		this.http_read_timeout = http_read_timeout;
		this.isPush = isPush;
	}

	@Override
	public String toString() {
		return "RequestDataStore [user_msisdn=" + user_msisdn + ", dialog_id=" + dialog_id + ", cnccode=" + cnccode
				+ ", url=" + url + ", sessionId=" + sessionId + ", short_code=" + short_code + ", http_read_timeout="
				+ http_read_timeout + ", isPush=" + isPush + "]";
	}

}
