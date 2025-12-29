package com.telemune.bean;

public class AdminUserReqBean {

	private String userName;
	private String password;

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

	public AdminUserReqBean() {
		super();
		// TODO Auto-generated constructor stub
	}

	public AdminUserReqBean(String userName, String password) {
		super();
		this.userName = userName;
		this.password = password;
	}

	@Override
	public String toString() {
		return "AdminUserReqBean [userName=" + userName + ", password=" + password + "]";
	}

}
