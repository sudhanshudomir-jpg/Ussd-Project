package com.telemune.services.impl;


import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.telemune.bean.ConClient;
import com.telemune.bean.GlobalObject;
import com.telemune.repo.ServiceCodesRepository;
import com.telemune.service.ConClientService;

@Service
public class ConClientServiceImple implements ConClientService {

	private static final Logger logger = LoggerFactory.getLogger(ConClientServiceImple.class);

	@Autowired
	private ServiceCodesRepository codesRepository;

	String userName = null;
	String password = null;

	@PostConstruct
	public void init() {
	    settingDataofClient();  // Load shortcodes at startup
	}
	
	@Override
	public void settingDataofClient() {
		logger.info("Inside settingDataofClient =================    ");
	
	    GlobalObject.clientList.clear();  

//		List<UrlDetailsWithUser> urlData = new ArrayList<>();
		List<Object[]> result = codesRepository.urlBasedData(); // Fetch raw query results

		if (result == null || result.isEmpty()) {
			logger.warn("No data found in urlBasedData()");
			return;
		}

		for (Object[] userUrl : result) {
			try {
				userName = (userUrl[0] != null) ? (String) userUrl[0] : "";
				password = (userUrl[1] != null) ? (String) userUrl[1] : "";
				String interfaceType = (userUrl[2] != null) ? (String) userUrl[2] : "";
				String url = (userUrl[3] != null) ? (String) userUrl[3] : "";
				int httpReadTimeout = (userUrl[4] != null) ? (Integer) userUrl[4] : -1;
				String shortcode = (userUrl[5] != null) ? (String) userUrl[5] : ""; // Extracting shortcode
				String serviceName = (userUrl[6] != null) ? (String) userUrl[6] : "";
				String errorResp = (userUrl[7] != null) ? (String) userUrl[7] : "";

				ConClient conClient = new ConClient(userName, password, interfaceType, url, httpReadTimeout, shortcode,
						serviceName, errorResp);
				conClient.setShortcode(shortcode); // Explicitly setting shortcode

//				logger.info("Created ConClient: {}", conClient);

				if (httpReadTimeout == -1) {
//					logger.info("http_read_timeout is -1, setting to default: {}", GlobalObject.HTTP_READ_TIMEOUT);
					conClient.setHttp_read_timeout(GlobalObject.HTTP_READ_TIMEOUT);
				} else {
					logger.debug("Existing http_read_timeout = {}", httpReadTimeout);
				}

				if (shortcode != null && !shortcode.isEmpty()) {
					GlobalObject.clientList.put(shortcode, conClient);
//					logger.info("Added to clientList: key={}, value={}", shortcode, conClient);
//					logger.info("Current clientList: {}", GlobalObject.clientList);

					
				} else {
					logger.warn("Skipping client due to missing shortcode: {}", conClient);
				}
			} catch (Exception e) {
				logger.error("Error processing userUrl: " + Arrays.toString(userUrl), e);
			}
		}

		try {
			List<Object[]> result1 = codesRepository.serviceCodesUrlData(); // Fetch raw query results

			if (result1 == null || result1.isEmpty()) {
				logger.warn("No data found in serviceCodesUrlData()");
				return;
			}

			for (Object[] row : result1) {
				try {
					String url = (row[0] != null) ? (String) row[0] : "";
					int httpReadTimeout = (row[1] != null) ? (Integer) row[1] : -1;
					String shortcode = (row[2] != null) ? (String) row[2] : ""; // Extracting shortCode
					String serviceName = (row[3] != null) ? (String) row[3] : "";
					String errorResp = (row[4] != null) ? (String) row[4] : "";

					ConClient conClient = new ConClient();
//					conClient.setUser_name("NA");
//					conClient.setPassword("NA");
					conClient.setUser_name(userName);
					conClient.setPassword(password);
					conClient.setService_type("EXE");
					conClient.setUrl(url);
					conClient.setError_resp(errorResp);
					conClient.setService_name(serviceName);
					conClient.setShortcode(shortcode);

					if (httpReadTimeout == -1) {
//						logger.info("http_read_timeout is -1, setting to default: {}", GlobalObject.HTTP_READ_TIMEOUT);
						conClient.setHttp_read_timeout(GlobalObject.HTTP_READ_TIMEOUT);
					} else {
						conClient.setHttp_read_timeout(httpReadTimeout);
//						logger.info("Existing http_read_timeout = {}", httpReadTimeout);
					}

					if (shortcode != null && !shortcode.isEmpty()) {
						GlobalObject.clientList.put(shortcode, conClient);
						
						
//						logger.info("Added to clientList: {}", shortcode);
//						logger.info("Current clientList: {}", GlobalObject.clientList);

					} else {
						logger.warn("Skipping client due to missing shortcode: {}", conClient);
					}
				} catch (Exception e) {
					logger.error("Error processing row: " + Arrays.toString(row), e);
				}
			}
		} catch (Exception e) {
			logger.error("Exception Inside settingDataofClient ===================  ", e);
		}

//		logger.info("Final stored shortcodes in clientList: {}", GlobalObject.clientList.keySet());
	}
}
