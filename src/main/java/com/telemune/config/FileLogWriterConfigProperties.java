package com.telemune.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "http.interface")
public class FileLogWriterConfigProperties {

    private String logFileName;
    private String logFilePath;
    private String archiveFileName;
    private String archiveFilePath;
    private int logFileInterval;

    // Getters and Setters
    public String getLogFileName() {
        return logFileName;
    }

    public void setLogFileName(String logFileName) {
        this.logFileName = logFileName;
    }

    public String getLogFilePath() {
        return logFilePath;
    }

    public void setLogFilePath(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    public String getArchiveFileName() {
        return archiveFileName;
    }

    public void setArchiveFileName(String archiveFileName) {
        this.archiveFileName = archiveFileName;
    }

    public String getArchiveFilePath() {
        return archiveFilePath;
    }

    public void setArchiveFilePath(String archiveFilePath) {
        this.archiveFilePath = archiveFilePath;
    }

    public int getLogFileInterval() {
        return logFileInterval;
    }

    public void setLogFileInterval(int logFileInterval) {
        this.logFileInterval = logFileInterval;
    }
}
