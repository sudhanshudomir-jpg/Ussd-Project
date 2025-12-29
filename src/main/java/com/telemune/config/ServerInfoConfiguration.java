package com.telemune.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ServerInfoConfiguration {
	@Value("${server.id}")
	private Integer serverId;

	public Integer getServerId() {
		return serverId;
	}

}
