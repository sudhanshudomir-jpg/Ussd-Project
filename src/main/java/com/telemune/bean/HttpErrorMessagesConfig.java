package com.telemune.bean;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Component
@PropertySource("classpath:application.properties")
public class HttpErrorMessagesConfig {


	@Value("${error.reqtype.missing}")
	private String missingReqTypeMessage;

	@Value("${error.reqtype.invalid}")
	private String invalidReqTypeMessage;

	@Value("${error.reqtype.parse}")
	private String reqTypeParseErrorMessage;

	@Value("${error.http.non200}")
	private String non200ResponseMessage;

	@Value("${error.http.null}")
	private String nullResponseMessage;

	@Value("${error.http.general}")
	private String httpErrorMessage;

	@Value("${status.reqtype.invalid}")
	private int invalidReqTypeStatus;

	@Value("${status.reqtype.missing}")
	private int missingReqTypeStatus;

	@Value("${status.reqtype.parse}")
	private int parseErrorStatus;

	@Value("${status.http.non200}")
	private int non200Status;

	@Value("${status.http.null}")
	private int nullResponseStatus;

	@Value("${status.http.general}")
	private int generalErrorStatus;

	// === GETTERS ===
	public String getMissingReqTypeMessage() {
		return missingReqTypeMessage;
	}

	public String getInvalidReqTypeMessage() {
		return invalidReqTypeMessage;
	}

	public String getReqTypeParseErrorMessage() {
		return reqTypeParseErrorMessage;
	}

	public String getNon200ResponseMessage() {
		return non200ResponseMessage;
	}

	public String getNullResponseMessage() {
		return nullResponseMessage;
	}

	public String getHttpErrorMessage() {
		return httpErrorMessage;
	}

	public int getInvalidReqTypeStatus() {
		return invalidReqTypeStatus;
	}

	public int getMissingReqTypeStatus() {
		return missingReqTypeStatus;
	}

	public int getParseErrorStatus() {
		return parseErrorStatus;
	}

	public int getNon200Status() {
		return non200Status;
	}

	public int getNullResponseStatus() {
		return nullResponseStatus;
	}

	public int getGeneralErrorStatus() {
		return generalErrorStatus;
	}
}
