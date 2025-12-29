package com.telemune.entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.DynamicInsert;

@Entity
@DynamicInsert
@Table(name = "service_codes")
public class ServiceCodes {
	@Id
//	@NotNull
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CODE_ID")
	private int codeId;
	@Column(name = "CODE")
	private String code;
	@Column(name = "SERVICE_NAME")
	private String serviceName;
	@Column(name = "DESCRIPTION")
	private String description;
	@Column(name = "CREATION_DATE")
	private Timestamp createDate;
	@Column(name = "User_Id")
	private int userId;
	@Column(name = "ERROR_RESP")
	private String errorResp;
	@Column(name = "INTERFACE_TYPE")
	private String interfaceType;
	@Column(name = "SERVICE_DETAIL")
	private String serviceDetail;
	@Column(name = "URL")
	private String url;
	@Column(name = "HTTP_READ_TIMEOUT")
	private int httpReadTimeout;
	@Column(name="ENABLE_LIST")
	private int enable_list;
	
	
	
	public int getHttpReadTimeout() {
		return httpReadTimeout;
	}

	public void setHttpReadTimeout(int httpReadTimeout) {
		this.httpReadTimeout = httpReadTimeout;
	}

	public ServiceCodes(@NotNull int codeId, String code, String serviceName, String description, Timestamp createDate,
			int userId, String errorResp, String interfaceType, String serviceDetail, String url, int httpReadTimeout,
			int enable_list) {
		super();
		this.codeId = codeId;
		this.code = code;
		this.serviceName = serviceName;
		this.description = description;
		this.createDate = createDate;
		this.userId = userId;
		this.errorResp = errorResp;
		this.interfaceType = interfaceType;
		this.serviceDetail = serviceDetail;
		this.url = url;
		this.httpReadTimeout = httpReadTimeout;
		this.enable_list = enable_list;
	}

	public int getEnable_list() {
		return enable_list;
	}

	public void setEnable_list(int enable_list) {
		this.enable_list = enable_list;
	}

	public int getCodeId() {
		return codeId;
	}

	public String getCode() {
		return code;
	}

	public String getServiceName() {
		return serviceName;
	}

	public String getDescription() {
		return description;
	}

	public Timestamp getCreateDate() {
		return createDate;
	}

	public int getUserId() {
		return userId;
	}

	public String getErrorResp() {
		return errorResp;
	}

	public String getInterfaceType() {
		return interfaceType;
	}

	public String getServiceDetail() {
		return serviceDetail;
	}

	public String getUrl() {
		return url;
	}

	public void setCodeId(int codeId) {
		this.codeId = codeId;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public void setErrorResp(String errorResp) {
		this.errorResp = errorResp;
	}

	public void setInterfaceType(String interfaceType) {
		this.interfaceType = interfaceType;
	}

	public void setServiceDetail(String serviceDetail) {
		this.serviceDetail = serviceDetail;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	@Override
	public String toString() {
		return "ServiceCodes [codeId=" + codeId + ", code=" + code + ", serviceName=" + serviceName + ", description="
				+ description + ", createDate=" + createDate + ", userId=" + userId + ", errorResp=" + errorResp
				+ ", interfaceType=" + interfaceType + ", serviceDetail=" + serviceDetail + ", url=" + url
				+ ", httpReadTimeout=" + httpReadTimeout + ", enable_list=" + enable_list + "]";
	}


}
