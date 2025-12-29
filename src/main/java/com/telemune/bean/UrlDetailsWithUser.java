package com.telemune.bean;

import javax.persistence.Column;

public class UrlDetailsWithUser {

    private String userName;
    private String password;
    private String interfaceType;
    private String url;
    private Integer httpReadTimeout;
    private String code;
    private String serviceName;
    private String errorResp;

  

	public UrlDetailsWithUser(String userName, String password, String interfaceType, String url,
			Integer httpReadTimeout, String code, String serviceName, String errorResp) {
		super();
		this.userName = userName;
		this.password = password;
		this.interfaceType = interfaceType;
		this.url = url;
		this.httpReadTimeout = httpReadTimeout;
		this.code = code;
		this.serviceName = serviceName;
		this.errorResp = errorResp;
	}

	// Getters and Setters
    @Column(name = "USER_NAME")
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Column(name = "PASSWORD")
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Column(name = "INTERFACE_TYPE")
    public String getInterfaceType() {
        return interfaceType;
    }

    public void setInterfaceType(String interfaceType) {
        this.interfaceType = interfaceType;
    }

    @Column(name = "URL")
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Column(name = "HTTP_READ_TIMEOUT")
    public Integer getHttpReadTimeout() {
        return httpReadTimeout;
    }

    public void setHttpReadTimeout(Integer httpReadTimeout) {
        this.httpReadTimeout = httpReadTimeout;
    }

    @Column(name = "CODE")
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Column(name = "SERVICE_NAME")
    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    @Column(name = "ERROR_RESP")
    public String getErrorResp() {
        return errorResp;
    }

    public void setErrorResp(String errorResp) {
        this.errorResp = errorResp;
    }
}
