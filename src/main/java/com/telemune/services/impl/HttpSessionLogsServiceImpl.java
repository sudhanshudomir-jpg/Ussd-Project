package com.telemune.services.impl;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.telemune.entity.HttpSessionLogsEntity;
import com.telemune.repo.HttpSessioLogsRepository;

@Service
public class HttpSessionLogsServiceImpl {

	private static final Logger logger = LoggerFactory.getLogger(HttpSessionLogsServiceImpl.class);

	@Autowired
	private HttpSessioLogsRepository httpSessionLogsRepository;

	public void saveSessionLog(String msisdn, String shortcode, int numberOfItem, int statusCode,
			LocalDateTime startTime, LocalDateTime endTime, int serverId) {

		HttpSessionLogsEntity log = new HttpSessionLogsEntity();
		log.setMsisdn(msisdn);
		log.setShortcode(shortcode);
		log.setNumberOfItem(numberOfItem);
		log.setStatusCode(statusCode);
		log.setStartTime(startTime);
		log.setEndTime(endTime);
		log.setServerId(serverId);

		logger.info("Saving session log: {}", log);

		try {
			httpSessionLogsRepository.save(log);
			logger.info("Session log saved successfully.");
		} catch (Exception e) {
			logger.error("Error saving session log", e);
		}

		httpSessionLogsRepository.save(log);
	}
}
