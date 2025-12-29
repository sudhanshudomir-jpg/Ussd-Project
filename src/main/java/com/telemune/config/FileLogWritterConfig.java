package com.telemune.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import FileBaseLogging.FileLogWriter;


@Configuration
public class FileLogWritterConfig {
	
	private static FileLogWriter fileLogWriter = new FileLogWriter();
	
	@Bean
	public FileLogWriter getFileLogWriter()
	{
		
		return fileLogWriter;
	}
}
