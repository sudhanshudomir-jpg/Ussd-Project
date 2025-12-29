package com.telemune;

import com.telemune.bean.AppConfigProperties;
import com.telemune.bean.GlobalObject;
import com.telemune.bean.UrlDetailsWithUser;
import com.telemune.config.FileLogWriterConfigProperties;
import com.telemune.config.FileLogWritterConfig;
import com.telemune.entity.UssdErrorCodes;
import com.telemune.service.CacheLoaderService;
import com.telemune.services.impl.SocketService;

import java.util.List;
import javax.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main entry point for the HttpInterface Spring Boot Final Application.
 * This class initializes the application, loads configurations, and starts
 * essential services like socket communication and cache loading.
 */
@SpringBootApplication
@EnableAsync
public class HttpInterfaceSpringBootFinalApplication {

    private static final Logger logger = LogManager.getLogger(HttpInterfaceSpringBootFinalApplication.class);

    private final FileLogWriterConfigProperties configProperties;
    private final FileLogWritterConfig writterConfig;
    private final SocketService socketService;
    private final CacheLoaderService cacheLoader;
    private final AppConfigProperties appConfigProperties;

    private static final String VERSION = "0.0.0.1"; // Use conventional static final for constants

    
    public HttpInterfaceSpringBootFinalApplication(
            FileLogWriterConfigProperties configProperties,
            FileLogWritterConfig writterConfig,
            SocketService socketService,
            CacheLoaderService cacheLoader,
            AppConfigProperties appConfigProperties) {
        this.configProperties = configProperties;
        this.writterConfig = writterConfig;
        this.socketService = socketService;
        this.cacheLoader = cacheLoader;
        this.appConfigProperties = appConfigProperties;
    }

    public static void main(String[] args) {
        SpringApplication.run(HttpInterfaceSpringBootFinalApplication.class, args);
        logVersionInfo(); // No need to pass version, it's a constant
        logger.info("--------------------------------- HttpInterface API Initialized ----------------------------------------");
    }

    @PostConstruct
    public void init() {
        logger.info("Loading initial application data and configurations...");
        try {
            loadFileLogWriterConfiguration();
            loadApplicationDataAndStartServices();
        } catch (Exception e) {
            logger.error("Failed to initialize application data or services: " , e); // Use error level for critical failures
        }
    }

    /**
     * Loads file log writer configuration from properties.
     */
    private void loadFileLogWriterConfiguration() {
        logger.debug("Attempting to load FileLogWriter configuration."); // Use debug for less critical info
        try {
            writterConfig.getFileLogWriter().setFilename(configProperties.getLogFileName());
            writterConfig.getFileLogWriter().setFilePath(configProperties.getLogFilePath());
            writterConfig.getFileLogWriter().setArchiveFilename(configProperties.getArchiveFileName());
            writterConfig.getFileLogWriter().setArchiveFilePath(configProperties.getArchiveFilePath());
            writterConfig.getFileLogWriter().setNewFileInterval(configProperties.getLogFileInterval());
            writterConfig.getFileLogWriter().initialize();
            logger.info("FileLogWriter configuration loaded successfully.");
        } catch (Exception e) {
            logger.error("Exception occurred while loading FileLogWriter configuration.", e); // Log the full stack trace
        }
    }

    /**
     * Loads application data from cache and starts socket communication.
     */
    private void loadApplicationDataAndStartServices() {
        logger.debug("Loading application data from cache and starting services.");
        try {
            List<UrlDetailsWithUser> urlBasedDataList = cacheLoader.getUrlBasedData();
            logger.info("Loaded {} URL-based data entries.", urlBasedDataList.size()); // Use parameterized logging

            List<UssdErrorCodes> ussdErrorList = cacheLoader.getUssdErrorCodes();
            logger.info("Loaded {} USSD error codes.", ussdErrorList.size());

            // Uncomment and use if ServiceCodesBean is needed
            // List<ServiceCodesBean> urlServiceCodeList = cacheLoader.loadUrlServiceCodes();
            // logger.info("Loaded {} URL service codes.", urlServiceCodeList.size());

            socketService.startSocketCommunication();
            logger.info("Socket communication started.");

            // Configure GlobalObject with properties
            GlobalObject.TIMEOUT = appConfigProperties.getCONNECTION_TIMEOUT();
            GlobalObject.HTTP_READ_TIMEOUT = appConfigProperties.getHTTP_READ_TIMEOUT();
            GlobalObject.MSGLENGTH = appConfigProperties.getMSGLENGTH();
            GlobalObject.RELOADTIME = appConfigProperties.getCACHE_RELOAD_TIME();
            GlobalObject.lang = appConfigProperties.getLanguage_id();
            GlobalObject.pull_header_enable = appConfigProperties.getPull_header_enable();
            GlobalObject.push_header_enable = appConfigProperties.getPush_header_enable();
            GlobalObject.encript_decript_flag = appConfigProperties.getEncript_decript_flag();
            logger.info("GlobalObject properties configured.");

        } catch (Exception e) {
            logger.error("Exception occurred during data loading or service startup: " ,e); // Log the full stack trace
        }
    }

    /**
     * Logs the application version and copyright information.
     */
    private static void logVersionInfo() {
        logger.info("HttpInterface New version = {}", VERSION); // Use parameterized logging
        logger.info("***********************************************************************************");
        logger.info("\n                           HttpInterface  Version [  {}  ]", VERSION); // Parameterized
        logger.info("Copyright @2025 Telemune Software Solutions Private Limited. All rights reserved");
        logger.info("\n                           Name of the Licensee: Telemune");
        logger.info("***********************************************************************************");
        logger.info("\n");
    }
}