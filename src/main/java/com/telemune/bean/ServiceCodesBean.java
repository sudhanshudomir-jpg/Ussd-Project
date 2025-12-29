package com.telemune.bean;

public class ServiceCodesBean {

	private String url;
	private int httpReadTimeout;
	private String code;
	private String serviceName;
	private String errorResp;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public int getHttpReadTimeout() {
		return httpReadTimeout;
	}

	public void setHttpReadTimeout(int httpReadTimeout) {
		this.httpReadTimeout = httpReadTimeout;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getServiceName() {
		return serviceName;
	}

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public String getErrorResp() {
		return errorResp;
	}

	public void setErrorResp(String errorResp) {
		this.errorResp = errorResp;
	}

	public ServiceCodesBean() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ServiceCodesBean(String url, int httpReadTimeout, String code, String serviceName, String errorResp) {
		super();
		this.url = url;
		this.httpReadTimeout = httpReadTimeout;
		this.code = code;
		this.serviceName = serviceName;
		this.errorResp = errorResp;
	}

	@Override
	public String toString() {
		return "ServiceCodesBean [url=" + url + ", httpReadTimeout=" + httpReadTimeout + ", code=" + code
				+ ", serviceName=" + serviceName + ", errorResp=" + errorResp + "]";
	}

}
