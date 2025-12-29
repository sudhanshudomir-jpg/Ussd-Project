package com.telemune.bean;
import java.io.Serializable;
import java.util.Objects;

public class UssdErrorCodeId implements Serializable {

    private Long errCode;
    private Integer langId;

    public UssdErrorCodeId() {
    }

    public UssdErrorCodeId(Long errCode, Integer langId) {
        this.errCode = errCode;
        this.langId = langId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UssdErrorCodeId)) return false;
        UssdErrorCodeId that = (UssdErrorCodeId) o;
        return Objects.equals(errCode, that.errCode) && Objects.equals(langId, that.langId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(errCode, langId);
    }
}