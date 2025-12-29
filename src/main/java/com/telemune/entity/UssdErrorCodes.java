package com.telemune.entity;

import javax.persistence.*;

import com.telemune.bean.UssdErrorCodeId;

@Entity
@IdClass(UssdErrorCodeId.class)
@Table(name = "ussd_error_code")
public class UssdErrorCodes {

	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ERR_CODE")
	private Long errCode;

	@Column(name = "ERR_STR", length = 120)
	private String errStr;
	
	@Id
	@Column(name = "LANG_ID")
	private Integer langId;

	
	
	
	public UssdErrorCodes(Long errCode, String errStr, Integer langId) {
		super();
		this.errCode = errCode;
		this.errStr = errStr;
		this.langId = langId;
	}

	public UssdErrorCodes() {
		super();
		// TODO Auto-generated constructor stub
	}

	// Getters and Setters
	public Long getErrCode() {
		return errCode;
	}

	public void setErrCode(Long errCode) {
		this.errCode = errCode;
	}

	public String getErrStr() {
		return errStr;
	}

	public void setErrStr(String errStr) {
		this.errStr = errStr;
	}

	public Integer getLangId() {
		return langId;
	}

	public void setLangId(Integer langId) {
		this.langId = langId;
	}

	@Override
	public String toString() {
		return "UssdErrorCode{" + "errCode=" + errCode + ", errStr='" + errStr + '\'' + ", langId=" + langId + '}';
	}
}
