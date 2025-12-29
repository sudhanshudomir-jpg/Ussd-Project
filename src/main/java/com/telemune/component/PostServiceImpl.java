package com.telemune.component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.telemune.bean.EncriptDecript;
import com.telemune.bean.GlobalObject;
import com.telemune.bean.HttpErrorMessagesConfig;
import com.telemune.bean.MsisdnDialogKey;
import com.telemune.bean.RequestDataLogs;
import com.telemune.bean.UserRequestData;
import com.telemune.requestBean.PullRequest;
import com.telemune.rsponseBean.PullResponse;

import reactor.core.publisher.Mono;
import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;

@Component
@Scope("prototype")
public class PostServiceImpl {

	private static final Logger logger = LoggerFactory.getLogger(PostServiceImpl.class);

	public UserRequestData data_obj;

	private int req_type;


	@Value("${ThirdPartyURL}")
	private String url;

	public static int httpStatusCode;

	private RestTemplate restTemplate;
	
	
	private HttpErrorMessagesConfig httpErrorMessagesConfig;

   public PostServiceImpl(RestTemplate restTemplate, HttpErrorMessagesConfig httpErrorMessagesConfig) {
        this.restTemplate = restTemplate;
        this.httpErrorMessagesConfig = httpErrorMessagesConfig;
    }


	public void callPostService(UserRequestData userReq, String url, int httpReadTimeOut, boolean isPush) {
	logger.info(" [{}] Inside callPostService() ========================= URL== {}, httpReadTimeOut== {}, IsPush== {}, userReq ===========   {}",
    userReq.getUser_msisdn(), url, httpReadTimeOut, isPush, userReq);


		data_obj = userReq;
		/*
		 * data_obj.setDialog_id(userReq.getDialog_id());
		 * data_obj.setErrCode(userReq.getErrCode());
		 * data_obj.setOp_code(userReq.getOp_code());
		 * data_obj.setShort_code(userReq.getShort_code()); data_obj.setPush(isPush);
		 * data_obj.setUser_data(userReq.getUser_data());
		 * data_obj.setUser_msisdn(userReq.getUser_msisdn());
		 * data_obj.setSessionId(userReq.getSessionId());
		 */
		if (url != null) {
			this.url = url;
		}

		if (url != null&&url.contains("https")) {
			logger.info("received HTTPs request ==========   ");
			disableAllCertificates();
			httpsRequest();
		} else {
			httpRequest();
		}

	}

	public void httpRequest() {
		try {
			if (GlobalObject.pull_header_enable == 1) {
				getHttpRequestByRequestHeaders();
			} else {
				getHttpRequestByRequestBody();
			}
		} catch (Exception e) {
			logger.error("Exception Inside httpRequest() ================== {}", e.getMessage(),e);

		}
	}

	public void httpsRequest() {
		if (GlobalObject.pull_header_enable == 1) {
			getHttpsRequestByRequestHeaders();
		} else {
			getHttpsRequestByRequestBody();
		}
	}

	public PullResponse getHttpRequestByRequestBody(){
		logger.info("[{}] Inside getHttpRequestByRequestBody", data_obj.getUser_msisdn());

		PullResponse resp = new PullResponse();
		ResponseEntity<String> responseEntity = null;
		Date sendingTime = new Date();

		try {
			if (data_obj == null) {
				logger.error("UserRequestData is NULL!");
				setErrorResponse("UserRequestData is null", GlobalObject.OP_CODE_4, 31);
				return resp;
			}

			logger.info("UserRequestData: OpCode={}, DialogId={}, Msisdn={}, User Data={}, SessionId={}",
					data_obj.getOp_code(), data_obj.getDialog_id(), data_obj.getUser_msisdn(), data_obj.getUser_data(),
					data_obj.getSessionId());

			PullRequest requestBody = createRequestBody1(data_obj);
			if (requestBody == null) {
				logger.error("PullRequest object is NULL!");
				setErrorResponse(httpErrorMessagesConfig.getMissingReqTypeMessage(), GlobalObject.OP_CODE_4, 31);
				return resp;
			}

			String requestText = convertToTextFormat(requestBody);
			
			if (requestText == null) {
				logger.error("[{}] Converted request text is NULL or EMPTY!", data_obj.getUser_msisdn());
				setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 31);
				return resp;
			}

			logger.info("[{}] Converted Request Text: {}", data_obj.getUser_msisdn(), requestText);


			if (GlobalObject.IS_ENCRIPTION_DESCRIPTION_ENABLE == 1) {
				requestText = EncriptDecript.encript(requestText);
				logger.info("Encryption is enabled");
			}

			try {
				requestText = URLEncoder.encode(requestText.replace("+", "%20"), StandardCharsets.UTF_8.toString());
			} catch (Exception e) {
				logger.error("Encoding failed: {}", e.getMessage(), e);
				setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
				return resp;
			}

		logger.info("[{}] Final Encoded Request Text: {}", data_obj.getUser_msisdn(), requestText);


			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
//			headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
//			headers.set("MSISDN", requestBody.getMsisdn());
//			headers.set("DIALOGID", requestBody.getDialogId());
//			headers.set("REQDATA", requestBody.getRequestData());
//			headers.set("REQUESTTYPE", requestBody.getRequestType());
//			headers.set("SESSIONID", requestBody.getSessionId());
//			headers.forEach((key, value) -> logger.info("Request Header - {}: {}", key, value));

			HttpEntity<String> entity = new HttpEntity<>(requestText, headers);
			logger.info("[{}] Sending HTTP Entity: {}", data_obj.getUser_msisdn(), entity);


			if (this.url == null || !this.url.startsWith("http")) {
				throw new IllegalArgumentException("Invalid URL: " + this.url);
			}

			responseEntity = restTemplate.postForEntity(this.url, entity, String.class);
			logger.info("[{}] Status Code: {}", data_obj.getUser_msisdn(), responseEntity.getStatusCode());
			logger.info("[{}] Headers: {}", data_obj.getUser_msisdn(), responseEntity.getHeaders());

//			logger.info("Body: {}", responseEntity.getHeaders().getFirst("RESPDATA"));
			int statusCode = responseEntity.getStatusCodeValue();
			httpStatusCode = statusCode;
			data_obj.setStatusCode(statusCode);
			resp = processResponse(responseEntity, data_obj, sendingTime, new Date());
			logger.info("resp =======  {}  ", resp);

			String responseData = resp.getResponseData();

			logger.info("[{}] responseData ===== {}", data_obj.getUser_msisdn(), responseData);

			if (responseData != null) {
				try {
					resp.setResponseData(URLDecoder.decode(responseData, "UTF-8"));
					logger.info("[{}] resp after decoded ===== {}", data_obj.getUser_msisdn(), resp);

				} catch (Exception e) {
					logger.warn("Response decoding failed", e);
					resp.setResponseData("");
				}
			} else {
				resp.setResponseData("");
			}

			
			return resp;

		} catch (RestClientException e) {
			int httpStatus = 0;
			if (e instanceof HttpStatusCodeException) {
				HttpStatusCodeException httpEx = (HttpStatusCodeException) e;
				httpStatus = httpEx.getRawStatusCode();
				logger.error("HTTP Request failed with status {}: {}", httpStatus, httpEx.getResponseBodyAsString());
			} else if (e instanceof ResourceAccessException) {
				Throwable cause = e.getCause();
				if (cause instanceof SocketTimeoutException) {
					logger.error("Socket timeout........ {}", cause.getMessage());
					setErrorResponse(httpErrorMessagesConfig.getHttpErrorMessage(), GlobalObject.OP_CODE_4, 31);
				} else {
					logger.error("Resource access error {}: " , e.getMessage());
				}
			} else {
				logger.error("HTTP Request failed: {}", e.getMessage());
			}
			setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
		
			return resp;

		} catch (Exception e) {
			
			logger.error("Unexpected error: {}", e.getMessage(), e);
			
//			logFinalStatus(data_obj, sendingTime, httpStatus);
			setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
			return resp;
		}
	}

	private PullRequest createRequestBody1(UserRequestData dataObj) {
		logger.info("[{}] Inside createRequestBody1() =======  UserRequestData: {}", data_obj.getUser_msisdn(), dataObj);
		if (dataObj == null) {
			logger.error("UserRequestData is NULL in createRequestBody!");
			return null;
		}

		PullRequest requestBody = new PullRequest();
		requestBody.setRequestType(safeString(dataObj.getOp_code()));
		requestBody.setDialogId(safeString(dataObj.getDialog_id()));
		requestBody.setMsisdn(safeString(dataObj.getUser_msisdn()));
		requestBody.setRequestData(safeString(dataObj.getUser_data()));
		requestBody.setSessionId(safeString(dataObj.getSessionId()));
		requestBody.setConnection("close");

		logger.info("[{}] Created RequestBody: {}", data_obj.getUser_msisdn(), requestBody);

		try {
			RequestDataLogs requestDataLogs = new RequestDataLogs(requestBody.getMsisdn(), requestBody.getDialogId(),
					requestBody.getRequestType(), requestBody.getSessionId(), requestBody.getRequestData());
			logger.info("[{}] requestDataLogs =========   {}", data_obj.getUser_msisdn(), requestDataLogs);

//
//			String logLine = "msisdn=" + requestDataLogs.getMsisdn() + ", dialogId=" + requestDataLogs.getDialogId()
//					+ ", opCode=" + requestDataLogs.getOpCode() + ", shortcode=" + requestDataLogs.getShortcode();
//			logger.info("[{}] logLine ========  {}", data_obj.getUser_msisdn(), logLine);
			// logWritterConfig.getFileLogWriter().writeLog(logLine);
		} catch (Exception e) {
			logger.error("Exception while logging RequestDataLogs", e);
		}
		return requestBody;
	}




	private PullResponse processResponse(ResponseEntity<String> responseEntity, UserRequestData dataObj,
			Date sendingTime, Date responseTime) {
	logger.info("[{}] Inside processResponse... =====    UserRequestData =====  {}", data_obj.getUser_msisdn(), dataObj);

		int statusCode = responseEntity.getStatusCodeValue();
		logger.info("[{}] HTTP Status Code: {}", data_obj.getUser_msisdn(), statusCode);
		data_obj.setStatusCode(statusCode);
		PullResponse responseBody = new PullResponse();

		try {
			if (statusCode == HttpStatus.OK.value()) {
				long difference = getTimeDifference(sendingTime, responseTime);
			logger.info("[{}] HTTP Status [{}] Response Time [{} seconds]", data_obj.getUser_msisdn(), statusCode, difference);


//				String reqType = responseEntity.getHeaders().getFirst("REQTYPE");
//				String reqData = responseEntity.getHeaders().getFirst("RESPDATA");
				String reqType = null;
				String reqData = null;
                logger.info("[{}] responseEntity.getHeaders() ======== {}", data_obj.getUser_msisdn(), responseEntity.getHeaders());

//				 added on 26 May for body and header data
				if (responseEntity.getHeaders().containsKey("REQTYPE")
						&& responseEntity.getHeaders().containsKey("RESPDATA")) {
					// Legacy/USSD response
					reqType = responseEntity.getHeaders().getFirst("REQTYPE");
					reqData = responseEntity.getHeaders().getFirst("RESPDATA");
					String respData = URLDecoder.decode(reqData, "UTF-8");
					logger.info("[{}] Decoded Response Data: {}", data_obj.getUser_msisdn(), respData);


				} else {
					// Modern JSON response
//					ObjectMapper mapper = new ObjectMapper();
					String respBody = responseEntity.getBody();
					logger.info("{} respBody ============   {}", data_obj.getUser_msisdn(), respBody);
//					JsonNode root = mapper.readTree(respBody);
//					String msisdn = root.path("msisdn").asText();
//					JsonNode packs = root.path("pack_details");
					// process packs...
				}

				logger.info("[{}] Raw Response ReqType: {}", data_obj.getUser_msisdn(), reqType);
				logger.info("[{}] Raw Response RespData: {}", data_obj.getUser_msisdn(), reqData);


				if (reqType == null || reqType.trim().isEmpty() || reqData == null || reqData.trim().isEmpty()) {
					logger.warn("Invalid or empty response headers: REQTYPE or RESPDATA missing");
					return responseBody;
				}

				String decodedResponseData = URLDecoder.decode(reqData, StandardCharsets.UTF_8.name());
				logger.info("[{}] Decoded Response Data: {}", data_obj.getUser_msisdn(), decodedResponseData);


				responseBody.setRequestType(reqType);
				responseBody.setResponseData(decodedResponseData);

				// Update user request data object
				dataObj.setUser_data(decodedResponseData);
				logger.info("[{}] responseBody ==========   {}", data_obj.getUser_msisdn(), responseBody);


				try {
					int reqTypeInt = Integer.parseInt(reqType);
					dataObj.setReq_id(reqTypeInt);
				} catch (NumberFormatException nfe) {
					logger.warn("Unable to parse reqType to int: {}", reqType);
					dataObj.setReq_id(-1); // or your error code
				}
				// Ensure further processing of the response body and data object
				validateAndProcessResponse(responseBody, dataObj);
			} else {
				logger.warn("HTTP Status [{}] - Not OK, skipping processing", statusCode);
			}
		} catch (Exception e) {
			logger.error("Exception occurred inside processResponse: {}", e.getMessage(), e);
		}

		return responseBody;
	}

	// Converts request to text format
	private String convertToTextFormat(PullRequest requestBody) {
		logger.info("[{}] Inside convertToTextFormat()  ====  PullRequest =====  {}", data_obj.getUser_msisdn(), requestBody);


		if (requestBody == null) {
			logger.error("PullRequest object is NULL in convertToTextFormat!");
			return "";
		}
		return "MSISDN=" + safeString(requestBody.getMsisdn()) + "\n" + "DIALOGID="
				+ safeString(requestBody.getDialogId()) + "\n" + "REQDATA=" + safeString(requestBody.getRequestData())
				+ "\n" + "REQUESTTYPE=" + safeString(requestBody.getRequestType()) + "\n" + "SESSIONID="
				+ safeString(requestBody.getSessionId());
	}

	// Ensures null safety
	private String safeString(Object obj) {
		return obj != null ? obj.toString() : "";
	}

	private void validateAndProcessResponse(PullResponse responseBody, UserRequestData dataObj) {
logger.info("[{}] Inside validateAndProcessResponse() ============================  responseBody ====  {}, UserRequestData ===  {}", 
    data_obj.getUser_msisdn(), responseBody, dataObj);

		try {
			int reqType = Integer.parseInt(responseBody.getRequestType());
			if (reqType != GlobalObject.OP_CODE_2 && reqType != GlobalObject.OP_CODE_4 && reqType != GlobalObject.OP_CODE_11) {
				logger.info("REQTYPE is INVALID SESSION STOP");
				setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
				return;
			}

			logger.info("[{}] reqType ======   {}", data_obj.getUser_msisdn(), reqType);


			MsisdnDialogKey key = new MsisdnDialogKey(data_obj.getUser_msisdn(),String.valueOf( data_obj.getDialog_id()));

			if (data_obj.getOp_code() == 6 || data_obj.getOp_code() == 10) {
				logger.info("[{}] Session is abort from router", data_obj.getUser_msisdn());
				if (GlobalObject.mp.get(key) != null) {
					logger.debug("Remove entry from Hash Map when session abort from router");
					GlobalObject.mp.remove(key);
					logger.info("removing key from Global.mp {}", key);

				}
			} else {
				if (data_obj.getOp_code() == 9) {
					reqType = 4;
				} else {
					if (req_type == 2)
						reqType = 2;
					else if (req_type == 4)
						reqType = 4;
					else if (req_type == 11)
						reqType = 11;
				}
				if (reqType == 4 || reqType == 11) {
					if (GlobalObject.mp.get(key) != null) {
						logger.debug("Remove entry from Hash Map when user send opcode 4 for termination");
						GlobalObject.mp.remove(key);
					   logger.info("removing key from Global.mp {}", key);

					}
				}
				data_obj.setOp_code(reqType);
				data_obj.setErrCode(0);
				try {
					GlobalObject.datasendque.put(data_obj);
				} catch (InterruptedException e) {
					logger.info("InterruptedException ========= {}", e);
					e.printStackTrace();
				}
			}
		} catch (NumberFormatException e) {
			logger.error("Error parsing request type: {}", e.getMessage());
			setErrorResponse("Unknown Error", 4, 32);
		}
	}

	
	
//	private void validateAndProcessResponse(PullResponse responseBody, UserRequestData dataObj) {
//		logger.info("[" + data_obj.getUser_msisdn()
//				+ "] Inside validateAndProcessResponse() ============================  responseBody ====  "
//				+ responseBody + ", UserRequestData ===  " + dataObj);
//		try {
//			int reqType = Integer.parseInt(responseBody.getRequestType());
//			if (reqType != 2 && reqType != 4 && reqType != 11) {
//				logger.info("REQTYPE is INVALID SESSION STOP");
//				setErrorResponse("Unknown Error", 4, 32);
//				return;
//			}
////			handleSessionTermination(dataObj, reqType);
//			logger.info("[" + data_obj.getUser_msisdn() + "] reqType ======   " + reqType);
////			changes on 19 may 
//			if (data_obj.getOp_code() == 6 || data_obj.getOp_code() == 10) {
//				logger.info("[" + data_obj.getUser_msisdn() + "] Session is abort from router");
//				if (GlobalObject.mp.get(data_obj.user_msisdn) != null) {
//					logger.debug("Remove entry from Hash Map when session abort from router");
//					GlobalObject.mp.remove(data_obj.user_msisdn);
//				}
//			} else {
//				if (data_obj.getOp_code() == 9) {
//					reqType = 4;
//				} else {
//					if (req_type == 2)
//						reqType = 2;
//					else if (req_type == 4)
//						reqType = 4;
//					else if (req_type == 11)
//						reqType = 11;
//				}
//				if (reqType == 4 || reqType == 11) {
//					if (GlobalObject.mp.get(data_obj.getUser_msisdn()) != null) {
//						logger.debug("Remove entry from Hash Map when user send opcode 4 for termination");
//						GlobalObject.mp.remove(data_obj.getUser_msisdn());
//					}
//				}
//				data_obj.setOp_code(reqType);
//				data_obj.setErrCode(0);
////                logger.info("statusLine>>>" + response.getStatusLine());
//				try {
//					GlobalObject.datasendque.put(data_obj);
//				} catch (InterruptedException e) {
//					logger.info("InterruptedException =========  " + e);
//					e.printStackTrace();
//				}
//			}
//		} catch (NumberFormatException e) {
//			logger.error("Error parsing request type: {}", e.getMessage());
//			setErrorResponse("Unknown Error", 4, 32);
//		}
//	}

	///////////////////////////////////////////// change on 16 june
	public void getHttpRequestByRequestHeaders() {
	    logger.info("[{}] Inside getHttpRequestByRequestHeaders()=========\n  ======= Sending HTTP request to: {}",
	            data_obj.getUser_msisdn(), url);

	    ClientResponse response = null;
	    Date sendingTime = new Date();
	    Date responseTime = null;
	    int opcode = 0;
	    String respData = null;
	    String reqTypeHeader = null;
	    int statusCode = 0;

	    MsisdnDialogKey key = new MsisdnDialogKey(data_obj.getUser_msisdn(),String.valueOf(data_obj.getDialog_id()));

	    try {
	        HttpHeaders headers = new HttpHeaders();
	        headers.set("MSISDN", String.valueOf(data_obj.getUser_msisdn()));
	        headers.set("DIALOGID", String.valueOf(data_obj.getDialog_id()));
	        headers.set("REQDATA", String.valueOf(data_obj.getUser_data()));
	        headers.set("REQUESTTYPE", String.valueOf(data_obj.getOp_code()));
	        headers.set("SESSIONID", String.valueOf(data_obj.getSessionId()));
	        headers.set("Connection", "close");

			logger.info("[{}] Headers: {}", data_obj.getUser_msisdn(), headers);

	        HttpClient customHttpClient = HttpClient.create()
	                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, GlobalObject.TIMEOUT)
	                .responseTimeout(Duration.ofMillis(data_obj.getHttp_read_timeout())); // Dynamic per request

	        WebClient customWebClient = WebClient.builder()
	                .clientConnector(new ReactorClientHttpConnector(customHttpClient))
	                .build();

	        Mono<ClientResponse> responseMono = customWebClient.post()
	                .uri(url)
	                .headers(httpHeaders -> httpHeaders.addAll(headers))
	                .contentType(MediaType.APPLICATION_JSON)
	                .exchangeToMono(Mono::just);

	    logger.info("[{}] Configured timeouts => Connect: {} ms, Read: {} ms",
        data_obj.getUser_msisdn(), GlobalObject.TIMEOUT, data_obj.getHttp_read_timeout());


	        response = responseMono.block();
	      logger.info("[{}] response ===========   {}",
        data_obj.getUser_msisdn(),
        response != null ? response.headers().asHttpHeaders() : "null");

	        responseTime = new Date();

	        if (response != null) {
	            statusCode = response.statusCode().value();
	            data_obj.setStatusCode(statusCode);
	            httpStatusCode = statusCode;
	           logger.info("[{}] HTTP Status: {}", data_obj.getUser_msisdn(), statusCode);


	            if (statusCode == 200) {
	                long diff = (responseTime.getTime() - sendingTime.getTime()) / 1000;
	                logger.info("[{}] Response Time: {} seconds", data_obj.getUser_msisdn(), diff);


	                respData = response.headers().asHttpHeaders().getFirst("RESPDATA");

	                if (respData != null) {
	                    respData = XMLDecode(respData);
	                    respData = URLDecoder.decode(respData, "UTF-8");
	                    data_obj.setUser_data(respData);

	                    if (respData.getBytes().length >= GlobalObject.MSGLENGTH) {
	                        int tempLen = respData.getBytes().length - respData.length();
	                        data_obj.setUser_data(respData.substring(0, GlobalObject.MSGLENGTH - tempLen - 1));
	                    }
	                }

	                try {
	                    reqTypeHeader = response.headers().asHttpHeaders().getFirst("REQTYPE");

	                    if (reqTypeHeader == null || reqTypeHeader.trim().isEmpty()) {
	                        logger.warn("REQTYPE is missing");
	                        data_obj.setStatusCode(httpErrorMessagesConfig.getMissingReqTypeStatus());
	                        this.setErrorResponse(httpErrorMessagesConfig.getMissingReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
	                        return;
	                    }

	                    int req_type = Integer.parseInt(reqTypeHeader);

	                    if (req_type != 2 && req_type != 4 && req_type != 11) {
	                        logger.warn("Invalid REQTYPE received: {}", req_type);
	                        this.setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
	                        return;
	                    }

	                    if (data_obj.getOp_code() == 6 || data_obj.getOp_code() == 10) {
	                      logger.info("[{}] Session is abort from router", data_obj.getUser_msisdn());

	                        if (GlobalObject.mp.get(key) != null) {
	                            logger.debug("Remove entry from Hash Map when session abort from router");
	                            logger.info("removing key from Global.mp {}", key);
	                            GlobalObject.mp.remove(key);
	                            
	                        }
	                    } else {
	                        if (data_obj.getOp_code() == 9) {
	                            opcode = 4;
	                        } else {
	                            if (req_type == 2)
	                                opcode = 2;
	                            else if (req_type == 4)
	                                opcode = 4;
	                            else if (req_type == 11)
	                                opcode = 11;
	                        }

	                        if (opcode == 4 || opcode == 11) {
	                            if (GlobalObject.mp.get(key) != null) {
	                                logger.debug("Remove entry from Hash Map when user send opcode 4 for termination");
	         					    logger.info("[{}] Remove entry from mp", data_obj.getUser_msisdn());
									logger.info("removing key from Global.mp {}", key);
	                                GlobalObject.mp.remove(key);
	                            }
	                        }

	                        data_obj.setOp_code(opcode);
	                        data_obj.setErrCode(0);
	                        GlobalObject.datasendque.put(data_obj);

	                     logger.debug("[{}] datasendque current size: {}", data_obj.getUser_msisdn(), GlobalObject.datasendque.size());
						logger.debug("[{}] datasendque content snapshot: {}", data_obj.getUser_msisdn(), GlobalObject.datasendque);

	                    }

	                } catch (Exception ex) {
	                    logger.error("REQTYPE parsing failed: {}", ex.getMessage());
	                    data_obj.setStatusCode(httpErrorMessagesConfig.getParseErrorStatus());
	                    this.setErrorResponse(httpErrorMessagesConfig.getReqTypeParseErrorMessage(), GlobalObject.OP_CODE_4, 32);
	                }
	            } else {
	                logger.warn("Non-200 HTTP status received: {}", statusCode);
	                data_obj.setStatusCode(statusCode);
	                this.setErrorResponse(httpErrorMessagesConfig.getNon200ResponseMessage(), GlobalObject.OP_CODE_4, 31);
	            }
	        } else {
	            logger.warn("Null HTTP response received");
	            data_obj.setStatusCode(httpErrorMessagesConfig.getNullResponseStatus());
	            this.setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
	        }
	    } catch (Exception e) {
	        logger.error("Exception occurred in HTTP request: {}", e.getMessage());
	        data_obj.setStatusCode(httpErrorMessagesConfig.getGeneralErrorStatus());
	        this.setErrorResponse(httpErrorMessagesConfig.getHttpErrorMessage(), GlobalObject.OP_CODE_4, 32);
	    }
	}


	///////////////////////////////////////////// change on 16 june

	private String XMLDecode(String input) {
		try {
			// Check if the string is Base64 encoded before decoding
			if (isBase64Encoded(input)) {
				byte[] decodedBytes = Base64.getDecoder().decode(input);
				return new String(decodedBytes, "UTF-8");
			}
			return input; // Return the input if it's not Base64
		} catch (IllegalArgumentException | java.io.UnsupportedEncodingException e) {
			logger.error("Error decoding Base64 string", e);
			return input; // Return the input if decoding fails
		}
	}

	private boolean isBase64Encoded(String str) {
		try {
			Base64.getDecoder().decode(str);
			return true;
		} catch (IllegalArgumentException e) {
			return false; // Not Base64-encoded
		}
	}

	private void setErrorResponse(String message, int opcode, int errCode) {
	  logger.info("[{}] ************************************ setErrorResponse ********************", data_obj.getUser_msisdn());

	    try {
	        if (data_obj == null) {
	            logger.error("data_obj is null, cannot set error response.");
	            return;
	        }
	        MsisdnDialogKey key = new MsisdnDialogKey(data_obj.getUser_msisdn(),String.valueOf(data_obj.getDialog_id()));

	        if (GlobalObject.mp.containsKey(key)) {
	           logger.debug("[{}] Removing entry from session map: {}", data_obj.getUser_msisdn(), key);
			   logger.info("removing key from Global.mp: {}", key);
	            GlobalObject.mp.remove(key);
	           
	        }

	        if (data_obj.getOp_code() == 6 || data_obj.getOp_code() == 10) {
	           logger.info("[{}] Session aborted for OpCode [{}]", data_obj.getUser_msisdn(), data_obj.getOp_code());
	        } else {
	            data_obj.setUser_data(message);
	            data_obj.setOp_code(opcode);
	            data_obj.setErrCode(errCode);

	           logger.debug("[{}] Pushing error response to data queue: {}", data_obj.getUser_msisdn(), data_obj);

	            GlobalObject.datasendque.put(data_obj);
				logger.info("[{}] Current data send queue size: {}", data_obj.getUser_msisdn(), GlobalObject.datasendque.size());

	        }

	     logger.info("[{}] Error response set successfully.", data_obj.getUser_msisdn());


	    } catch (Exception ex) {
	        logger.error("Exception while setting error response for MSISDN [{}], DialogID [{}], OpCode [{}]: {}",
	                data_obj.getUser_msisdn(), data_obj.getDialog_id(), data_obj.getOp_code(), ex.getMessage(), ex);
	    }
	}


	public void getHttpsRequestByRequestHeaders() {
	logger.info("[{}] Inside getHttpsRequestByRequestHeaders() ============================", data_obj.getUser_msisdn());
		String dialogId = String.valueOf(data_obj.getDialog_id());
		int statusCode1 = 0;
		Date sendingTime = null;
		Date responseTime = null;

		try {
			logger.info("[{}] URL is going to hit >>> [ {} ]", data_obj.getUser_msisdn(), this.url);
			URL u = new URL(url);
			HttpURLConnection httpurlcon = (HttpURLConnection) u.openConnection();

			httpurlcon.setConnectTimeout(GlobalObject.TIMEOUT);
			httpurlcon.setReadTimeout(GlobalObject.TIMEOUT);
			sendingTime = new Date();

			httpurlcon.setRequestProperty("REQUESTTYPE", String.valueOf(data_obj.getOp_code()));
			httpurlcon.setRequestProperty("DIALOGID", dialogId);
			httpurlcon.setRequestProperty("MSISDN", data_obj.getUser_msisdn());
			httpurlcon.setRequestProperty("REQDATA", data_obj.getUser_data());
			httpurlcon.setRequestProperty("SESSIONID", data_obj.sessionId);
			httpurlcon.setRequestMethod("POST");

			statusCode1 = httpurlcon.getResponseCode();
			responseTime = new Date();
			data_obj.setStatusCode(statusCode1);
			httpStatusCode = statusCode1;

			MsisdnDialogKey sessionKey = new MsisdnDialogKey(data_obj.getUser_msisdn(),String.valueOf(data_obj.getDialog_id()));

			if (statusCode1 == 200) {
				long difference = getTimeDifference(sendingTime, responseTime);
				logger.info("[{}] HTTP Status: [{}], Response Time: [{} Seconds]", 
    data_obj.getUser_msisdn(), statusCode1, difference);


				String decodedRespData = URLDecoder.decode(httpurlcon.getHeaderField("RESPDATA"), "UTF-8");
				decodedRespData = XMLDecode(decodedRespData);
			logger.info("[{}] Decoded Response: {}", data_obj.getUser_msisdn(), decodedRespData);

				data_obj.setUser_data(decodedRespData);
				if (decodedRespData.getBytes().length >= GlobalObject.MSGLENGTH) {
					int temp_len = decodedRespData.getBytes().length - decodedRespData.length();
					data_obj.setUser_data(decodedRespData.substring(0, GlobalObject.MSGLENGTH - temp_len - 1));
				}

				String reqHeader = httpurlcon.getHeaderField("REQTYPE");
				if (reqHeader == null) {
					logger.error("[{}] Missing REQTYPE header in response", data_obj.getUser_msisdn());
					data_obj.setStatusCode(httpErrorMessagesConfig.getMissingReqTypeStatus());
					setErrorResponse(httpErrorMessagesConfig.getMissingReqTypeMessage(), 4, 32);
					return;
				}

				try {
					int req_type = Integer.parseInt(URLDecoder.decode(reqHeader, "UTF-8"));
					if (req_type != 2 && req_type != 4 && req_type != 11) {
						logger.warn("REQTYPE [{}] is invalid. Session will be stopped.", req_type);
						setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
						return;
					}

					int opcode = 0;
					if (data_obj.getOp_code() == 6 || data_obj.getOp_code() == 10) {
						logger.info("[{}] Session aborted by router", data_obj.getUser_msisdn());
						logger.info("removing key from Global.mp: {}", sessionKey);
						GlobalObject.mp.remove(sessionKey);
						
					} else {
						opcode = (data_obj.getOp_code() == 9) ? 4 : req_type;

						if (opcode == 4 || opcode == 11) {
							logger.info("removing key from Global.mp: {}", sessionKey);
							GlobalObject.mp.remove(sessionKey);
							
						}

						data_obj.setOp_code(opcode);
						data_obj.setErrCode(0);
						GlobalObject.datasendque.put(data_obj);
						logger.info("[{}] Response pushed to datasendque: {}", data_obj.getUser_msisdn(), data_obj);
					}
				} catch (Exception ex) {
					logger.error("Error parsing REQTYPE: {}", ex.getMessage(), ex);
					data_obj.setStatusCode(httpErrorMessagesConfig.getParseErrorStatus());
					setErrorResponse(httpErrorMessagesConfig.getReqTypeParseErrorMessage(), GlobalObject.OP_CODE_4, 32);
				}
			} else {
				logger.warn("[{}] Non-200 HTTP Status [{}], generating error response", data_obj.getUser_msisdn(), statusCode1);
				setErrorResponse(httpErrorMessagesConfig.getNon200ResponseMessage(), GlobalObject.OP_CODE_4, 31);
			}
		} catch (ConnectException ce) {
			logger.error("Connection Exception: {}", ce.getMessage(), ce);
			data_obj.setStatusCode(httpErrorMessagesConfig.getNullResponseStatus());
			setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
		} catch (SocketTimeoutException ste) {
			logger.error("Socket Timeout Exception: {}", ste.getMessage(), ste);
			data_obj.setStatusCode(httpErrorMessagesConfig.getNullResponseStatus());
			setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
		} catch (Exception e) {
			logger.error("Unhandled Exception: {}", e.getMessage(), e);
			data_obj.setStatusCode(httpErrorMessagesConfig.getGeneralErrorStatus());
			setErrorResponse(httpErrorMessagesConfig.getHttpErrorMessage(), GlobalObject.OP_CODE_4, 32);
		}
	}

//	change on 13 jun

	private static final int DEFAULT_MSGLENGTH = 160;

	public void getHttpsRequestByRequestBody() {
		logger.info("[{}] Inside getHttpsRequestByRequestBody", data_obj.getUser_msisdn());
		logger.info("URL is going to hit >>> [ {} ]", this.url);

		if (data_obj == null) {
			logger.error("UserRequestData is NULL!");
			setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
			return;
		}

		logger.info("[{}] UserRequestData: OpCode={}, DialogId={}, Msisdn={}, User Data={}, SessionId={}",
        data_obj.getUser_msisdn(),
        data_obj.getOp_code(),
        data_obj.getDialog_id(),
        data_obj.getUser_msisdn(),
        data_obj.getUser_data(),
        data_obj.getSessionId());


		try {
			PullRequest reqBody = createRequestBody1(data_obj);
			if (reqBody == null) {
				logger.error("PullRequest is NULL");
				setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
				return;
			}

			String requestText = convertToTextFormat(reqBody);
			if (requestText == null || requestText.trim().isEmpty()) {
				logger.error("Request text is empty");
				setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
				return;
			}

			if (GlobalObject.IS_ENCRIPTION_DESCRIPTION_ENABLE == 1) {
				requestText = EncriptDecript.encript(requestText);
				logger.info("Encryption enabled for outgoing request");
			}

			requestText = requestText.replace("+", "%20");
			requestText = URLEncoder.encode(requestText, StandardCharsets.UTF_8.name());

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.setAccept(Collections.singletonList(MediaType.TEXT_HTML));
//			headers.set("MSISDN", reqBody.getMsisdn());
//			headers.set("DIALOGID", reqBody.getDialogId());
//			headers.set("REQDATA", reqBody.getRequestData());
//			headers.set("REQUESTTYPE", reqBody.getRequestType());

			HttpEntity<String> entity = new HttpEntity<>(requestText, headers);

			ResponseEntity<String> respEntity = restTemplate.postForEntity(this.url, entity, String.class);
			int httpStatus = respEntity.getStatusCodeValue();
			httpStatusCode = httpStatus;
			data_obj.setStatusCode(httpStatus);

			String rawResp = respEntity.getBody();
			if (rawResp == null || rawResp.trim().isEmpty()) {
				logger.error("Empty response from server");
				setErrorResponse(httpErrorMessagesConfig.getNullResponseMessage(), GlobalObject.OP_CODE_4, 31);
				return;
			}

			String urlDecoded = URLDecoder.decode(rawResp, StandardCharsets.UTF_8.name());
			if (GlobalObject.IS_ENCRIPTION_DESCRIPTION_ENABLE == 1 && isValidBase64(urlDecoded)) {
				try {
					rawResp = EncriptDecript.decript(urlDecoded);
				} catch (Exception ex) {
					logger.error("Decryption failed, using plain text", ex);
					rawResp = urlDecoded;
				}
			} else {
				rawResp = urlDecoded;
			}

			PullResponse pullResp;
			try {
				JsonElement je = new JsonParser().parse(rawResp);
				pullResp = je.isJsonObject()
					? new Gson().fromJson(je, PullResponse.class)
					: new PullResponse("2", rawResp);
			} catch (Exception ex) {
				logger.warn("Malformed JSON, fallback to default");
				pullResp = new PullResponse("2", rawResp);
			}

			String userData = XMLDecode(URLDecoder.decode(pullResp.getResponseData(), StandardCharsets.UTF_8.name()));
			if (userData.isEmpty()) {
				setErrorResponse("Empty user data", GlobalObject.OP_CODE_4, 32);
				return;
			}
			data_obj.setUser_data(userData);

			int msgLength = GlobalObject.MSGLENGTH > 0 ? GlobalObject.MSGLENGTH : DEFAULT_MSGLENGTH;
			if (userData.getBytes().length > msgLength) {
				int extra = userData.getBytes().length - userData.length();
				int maxLength = msgLength - extra - 1;
				if (maxLength >= 0 && maxLength < userData.length()) {
					data_obj.setUser_data(userData.substring(0, maxLength));
				}
			}

			int reqType;
			try {
				reqType = Integer.parseInt(URLDecoder.decode(pullResp.getRequestType(), StandardCharsets.UTF_8.name()));
			} catch (Exception ex) {
				setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), 4, 32);
				return;
			}

			if (reqType != 2 && reqType != 4 && reqType != 11) {
				setErrorResponse(httpErrorMessagesConfig.getHttpErrorMessage(), 4, 32);
				return;
			}

			int opcode = (data_obj.getOp_code() == 9) ? 4 : reqType;
			MsisdnDialogKey sessionKey = new MsisdnDialogKey(data_obj.getUser_msisdn(), String.valueOf(data_obj.getDialog_id()));

			if (opcode == 4 || opcode == 11) {
				logger.info("removing key from Global.mp {}", sessionKey);
				GlobalObject.mp.remove(sessionKey);
			}

			data_obj.setOp_code(opcode);
			data_obj.setErrCode(0);
			GlobalObject.datasendque.put(data_obj);

		} catch (Exception ex) {
			logger.error("Unexpected error", ex);
			setErrorResponse(httpErrorMessagesConfig.getInvalidReqTypeMessage(), GlobalObject.OP_CODE_4, 32);
		}
	}


	private boolean isValidBase64(String input) {
		if (input == null || input.isEmpty()) {
			return false;
		}
		// Base64 strings typically have length divisible by 4 (with padding)
		if (input.length() % 4 != 0) {
			return false;
		}
		// Check if string contains only valid Base64 characters
		return input.matches("^[A-Za-z0-9+/=]*$");
	}

	public String getStringFromInputStream(InputStream inputStream) {
		BufferedReader reader = null;
		StringBuilder stringBuilder = new StringBuilder();
		String line = null;

		try {
			reader = new BufferedReader(new InputStreamReader(inputStream));
			while ((line = reader.readLine()) != null) {
				stringBuilder.append(line);
			}
		} catch (IOException e) {
			logger.error("IOException occurred", e);

		} catch (Exception e) {
			logger.error("Exception occurred", e);
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (IOException e) {
					logger.error("IOException occurred", e);

				} catch (Exception e) {
					logger.error("Exception occurred", e);
				}
			}
		}
		return stringBuilder.toString();
	}

	public void disableAllCertificates() {
		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				public void checkClientTrusted(X509Certificate[] certs, String authType) {
				}

				public void checkServerTrusted(X509Certificate[] certs, String authType) {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, trustAllCerts, new java.security.SecureRandom());
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
			HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
		} catch (Exception e) {
			logger.error("Error disabling SSL certificates", e);
		}
	}

	private long getTimeDifference(Date start, Date end) {
		return (end.getTime() - start.getTime()) / 1000;
	}

}
