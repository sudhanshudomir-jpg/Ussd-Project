package com.telemune.bean;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "")
public class AppConfigProperties {

    private int CONNECTION_TIMEOUT;
    private int HTTP_READ_TIMEOUT;
    private int MSGLENGTH;
    private int CACHE_RELOAD_TIME;
    private int language_id;
    private int pull_header_enable;
    private int push_header_enable;
    private int encript_decript_flag;

    // Getters and Setters
    public int getCONNECTION_TIMEOUT() {
        return CONNECTION_TIMEOUT;
    }

    public void setCONNECTION_TIMEOUT(int CONNECTION_TIMEOUT) {
        this.CONNECTION_TIMEOUT = CONNECTION_TIMEOUT;
    }

    public int getHTTP_READ_TIMEOUT() {
        return HTTP_READ_TIMEOUT;
    }

    public void setHTTP_READ_TIMEOUT(int HTTP_READ_TIMEOUT) {
        this.HTTP_READ_TIMEOUT = HTTP_READ_TIMEOUT;
    }

    public int getMSGLENGTH() {
        return MSGLENGTH;
    }

    public void setMSGLENGTH(int MSGLENGTH) {
        this.MSGLENGTH = MSGLENGTH;
    }

    public int getCACHE_RELOAD_TIME() {
        return CACHE_RELOAD_TIME;
    }

    public void setCACHE_RELOAD_TIME(int CACHE_RELOAD_TIME) {
        this.CACHE_RELOAD_TIME = CACHE_RELOAD_TIME;
    }

    public int getLanguage_id() {
        return language_id;
    }

    public void setLanguage_id(int language_id) {
        this.language_id = language_id;
    }

    public int getPull_header_enable() {
        return pull_header_enable;
    }

    public void setPull_header_enable(int pull_header_enable) {
        this.pull_header_enable = pull_header_enable;
    }

    public int getPush_header_enable() {
        return push_header_enable;
    }

    public void setPush_header_enable(int push_header_enable) {
        this.push_header_enable = push_header_enable;
    }

    public int getEncript_decript_flag() {
        return encript_decript_flag;
    }

    public void setEncript_decript_flag(int encript_decript_flag) {
        this.encript_decript_flag = encript_decript_flag;
    }
}

