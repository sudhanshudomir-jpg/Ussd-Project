package com.telemune.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RouterConfig {

	@Value("${ROUTER.IP}")
	private String ip;

	@Value("${ROUTER.PORT}")
	private int port;

	@Value("${minThread}")
	private int minThread;

	@Value("${maxThread}")
	private int maxThread;

	@Value("${log.minThread}")
	private int logMinThread;

	@Value("${log.maxThread}")
	private int logMaxThread;
	
	
	public int getLogMinThread() {
		return logMinThread;
	}

	public void setLogMinThread(int logMinThread) {
		this.logMinThread = logMinThread;
	}

	public int getLogMaxThread() {
		return logMaxThread;
	}

	public void setLogMaxThread(int logMaxThread) {
		this.logMaxThread = logMaxThread;
	}

	public int getMinThread() {
		return minThread;
	}

	public int getMaxThread() {
		return maxThread;
	}

	public String getIp() {
		return ip;
	}

	public int getPort() {
		return port;
	}

}
