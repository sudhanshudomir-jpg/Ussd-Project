package com.telemune.component;

import java.util.concurrent.ScheduledFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.telemune.bean.ConClient;
import com.telemune.bean.GlobalObject;
import com.telemune.bean.MsisdnDialogKey;
import com.telemune.bean.RequestDataStore;
import com.telemune.bean.SessionLogBean;
import com.telemune.bean.UserRequestData;

@Service
public class DataQueueProcessor {

	private static final Logger logger = LoggerFactory.getLogger(DataQueueProcessor.class);

	private final FileLogWriter fileLogWriter;
	private final ApplicationContext context;

	public DataQueueProcessor(FileLogWriter fileLogWriter, ApplicationContext context) {
		this.fileLogWriter = fileLogWriter;
		this.context = context;
	}

	/**
	 * Asynchronously processes incoming USSD user requests based on the provided
	 * OpCode. This method is executed on a separate thread from the thread pool
	 * defined by "taskExecutor".
	 * <p>
	 * It handles different OpCodes with specific logic:
	 * <ul>
	 * <li>OpCode 1 - Handles initial session start requests</li>
	 * <li>OpCode 2 - Handles session continuation (next screen)</li>
	 * <li>OpCode 6, 10 - Handles user input submission or end of session</li>
	 * <li>Invalid OpCodes - Triggers error response logic</li>
	 * </ul>
	 * In case of any exceptions during processing, logs the error and ensures
	 * graceful failure handling.
	 *
	 * @param userRequest The user request data containing MSISDN, dialog ID,
	 *                    OpCode, user input, etc.
	 */

	@Async("taskExecutor")
	public void processingRequest(UserRequestData userRequest) {
		int lang = GlobalObject.lang;
		String msisdn = userRequest.getUser_msisdn();
		String userData = userRequest.getUser_data();

		logger.info("[{}] Inside processingRequest() - request: {}", msisdn, userRequest);
		logger.info("Language Id is {}", lang);

		try {
			int opCode = userRequest.getOp_code();

			if (opCode == GlobalObject.OP_CODE_1) {
				processOpCode1(userRequest, userData, lang);
			} else if (opCode == GlobalObject.OP_CODE_2) {
				processOpCode2(userRequest, userData, lang);
			} else if (opCode == GlobalObject.OP_CODE_6 || opCode == GlobalObject.OP_CODE_10) {
				processOpCode6or10(userRequest, userData);
			} else if (opCode == GlobalObject.OP_CODE_7) {
				processOpCode7(userRequest, userData, lang);
			} else {
				handleInvalidOpCode(userRequest, lang);
			}

		} catch (Exception e) {
			logger.error("Exception inside processingRequest(): {}", e.getMessage(), e);
		}
	}

	/**
	 * Handles processing of USSD session with OpCode 1.
	 * 
	 * This is the entry point when a new session starts. It matches the user input
	 * (typically a shortcode) to a configured `ConClient`. If matched, it
	 * initializes a new `RequestDataStore`, maps it in the global map, logs the
	 * session, and triggers the HTTP call using `PostServiceImpl`.
	 * 
	 * @param userRequest The user request containing session and user information.
	 * @param userData    The user input received (e.g., shortcode).
	 * @param lang        The language ID for localized error messages.
	 */

	private void processOpCode1(UserRequestData userRequest, String userData, int lang) {
		String msisdn = userRequest.getUser_msisdn();
		ConClient conClient = GlobalObject.clientList.get(userData);

		if (conClient == null) {
			conClient = tryShortcodeFallback(userData);
		}

		if (conClient == null) {
			logger.error("No matching ConClient found for: {}", userData);
			userRequest.setUser_data(GlobalObject.errorList.get("5_" + lang));
			String errorMsg = GlobalObject.errorList.get("5_" + lang);
			logger.info("Get response for msisdn {}: {}", msisdn, errorMsg);
			userRequest.setOp_code(GlobalObject.OP_CODE_4);
			userRequest.setErrCode(2);
			safelyPutToQueue(userRequest);
			return;
		}

		RequestDataStore req = new RequestDataStore();
		req.setUser_msisdn(msisdn);
		req.setDialog_id(userRequest.getDialog_id());
		req.setCnccode(conClient.getShortcode());
		req.setUrl(conClient.getUrl());
		req.setHttp_read_timeout(conClient.getHttp_read_timeout());
		String sessionId = generateSessionId(msisdn);
		req.setSessionId(sessionId);
		userRequest.setSessionId(sessionId);
		req.setPush(false);
		req.setShort_code("");

		MsisdnDialogKey sessionKey = new MsisdnDialogKey(msisdn, String.valueOf(req.getDialog_id()));
		GlobalObject.mp.put(sessionKey, req);

		logger.info("[{}] Mapped MSISDN to RequestDataStore: {} => {}", msisdn, msisdn, req);
		userRequest.setUserInputs(userData);
		fileLogWriter.logFinalStatus(userRequest);
		context.getBean(PostServiceImpl.class).callPostService(userRequest, conClient.getUrl(),
				conClient.getHttp_read_timeout(), false);
	}

	// opcode 7 for push session

	private void processOpCode7(UserRequestData userRequest, String userData, int lang) {
		logger.info("Inside PUSH request for UserRequestData: {}", userRequest);

		String sessionId = userRequest.getSessionId();
		logger.info("Session ID from userRequest: {}", sessionId);
		RequestDataStore req = (RequestDataStore) GlobalObject.pushReq.get(sessionId);

		if (req == null) {
			logger.warn("RequestDataStore not found for sessionId {}. User Data might be delayed or missing.",
					sessionId);
		}

		// Remove it now that we are processing this PUSH
		GlobalObject.pushReq.remove(sessionId);
		logger.info("Removed entry from pushReq map for sessionId {}", sessionId);

		String shortCode = req.getShort_code();
		if (shortCode == null || shortCode.isEmpty()) {
			logger.error("Short code not found in RequestDataStore for sessionId {}. Cannot proceed.", sessionId);
			return;
		}
		logger.info("Fetched short code: {}", shortCode);

		ConClient conClient = GlobalObject.clientList.get(shortCode);
		if (conClient == null) {
			logger.error("No matching ConClient found for shortCode {}. userData={}", shortCode, userData);
			return;
		}

		String msisdn = userRequest.getUser_msisdn();
		MsisdnDialogKey sessionKey = new MsisdnDialogKey(msisdn, String.valueOf(userRequest.getDialog_id()));
		logger.info("Session key In DataQueue Processor " + sessionKey);

		if (GlobalObject.mp.containsKey(sessionKey)) {
			logger.info("Removing existing mapping for {}", sessionKey);
			GlobalObject.mp.remove(sessionKey);
		}

		// Update URL/timeouts in the stored request
		req.setUrl(conClient.getUrl());
		req.setHttp_read_timeout(conClient.getHttp_read_timeout());
		GlobalObject.mp.put(sessionKey, req);
		logger.info("Added new mapping for {} => {}", sessionKey, req);

		// Handle missing dialog_id (when push comes before session starts)
		if (userRequest.getDialog_id() == -1) {
			String dialogId = GlobalObject.errorList.get(userRequest.getUser_data() + "_" + lang);
			if (dialogId != null) {
				userRequest.setDialog_id(Integer.parseInt(dialogId));
				userRequest.setOp_code(12);
				logger.info("Dialog ID was missing. Set dialogId={} and opCode=12", dialogId);
			} else {
				logger.warn("No fallback dialogId found in errorList for key {}_{}", userRequest.getUser_data(), lang);
			}
			// Trigger PostService to forward PUSH data
			try {
				PostServiceImpl postService = context.getBean(PostServiceImpl.class); // prototype bean
				postService.callPostService(userRequest, conClient.getUrl(), conClient.getHttp_read_timeout(),
						req.isPush());
				logger.info("PostService call successful for msisdn {} with shortCode {}", msisdn, shortCode);
			} catch (Exception e) {
				logger.error("Failed to call PostService for msisdn {}: {}", msisdn, e.getMessage(), e);
			}
		}

	}

	/**
	 * Processes requests with OpCode 2.
	 * <p>
	 * This method checks for an existing session using the MSISDN and dialog ID. If
	 * a session exists, it sets the user input, triggers an HTTP request using
	 * {@link PostServiceImpl}, and resets the timeout task. If no session is found,
	 * it logs a warning, prepares an error response, and puts it back in the send
	 * queue.
	 *
	 * @param userRequest the request data containing MSISDN, dialog ID, and other
	 *                    session-related values
	 * @param userData    the user input received for the session
	 * @param lang        the language ID used to fetch localized error messages
	 */

	private void processOpCode2(UserRequestData userRequest, String userData, int lang) {
		MsisdnDialogKey key = new MsisdnDialogKey(userRequest.getUser_msisdn(),
				String.valueOf(userRequest.getDialog_id()));
		RequestDataStore req = GlobalObject.mp.get(key);
		logger.info("Getting key in OpCode 2--->" + key);

		if (req == null) {
			logger.warn("[{}] No request found for MSISDN", userRequest.getUser_msisdn());
			userRequest.setUser_data(GlobalObject.errorList.get("2_" + lang));
			userRequest.setOp_code(GlobalObject.OP_CODE_4);
			userRequest.setErrCode(3);
			safelyPutToQueue(userRequest);
			return;
		}

		userRequest.setUserInputs(userData);
		userRequest.setSessionId(req.getSessionId()); 
		context.getBean(PostServiceImpl.class).callPostService(userRequest, req.getUrl(), req.getHttp_read_timeout(),
				req.isPush());

		ScheduledFuture<?> oldTask = GlobalObject.timeoutTasks.get(key);
		if (oldTask != null && !oldTask.isDone()) {
			oldTask.cancel(true);
			GlobalObject.executor.purge();
		}
		GlobalObject.timeoutTasks.remove(key);

		SessionLogBean sessionLogBean = GlobalObject.aggregatedValuesMap.get(key);
		if (sessionLogBean != null) {
			fileLogWriter.makeLogTimer(userRequest, sessionLogBean, key);
		}
	}

	/**
	 * Processes OpCode 6 or 10 by retrieving session data using the MSISDN and
	 * dialog ID, updating the user input, invoking the post service, and logging
	 * the final status.
	 *
	 * <p>
	 * This method is typically used when the user session reaches a completion or
	 * cancellation point (e.g., end of a USSD interaction), and ensures the session
	 * data is sent to the configured URL before logging the final state of the
	 * request.
	 * </p>
	 *
	 * @param userRequest the {@link UserRequestData} object containing session
	 *                    information
	 * @param userData    the final user input or response to be set before
	 *                    processing
	 */

	private void processOpCode6or10(UserRequestData userRequest, String userData) {
		MsisdnDialogKey key = new MsisdnDialogKey(userRequest.getUser_msisdn(),
				String.valueOf(userRequest.getDialog_id()));
		RequestDataStore req = GlobalObject.mp.get(key);

		if (req != null) {
			userRequest.setUserInputs(userData);
			userRequest.setSessionId(req.getSessionId()); 
			context.getBean(PostServiceImpl.class).callPostService(userRequest, req.getUrl(),
					req.getHttp_read_timeout(), false);
			fileLogWriter.logFinalStatus(userRequest);
		}
	}

	/**
	 * Handles an invalid operation code by setting an error message based on the
	 * language, updating the opcode to 4 (indicating error/final response), and
	 * placing the updated request into the data send queue.
	 *
	 * @param userRequest the {@link UserRequestData} containing the user's session
	 *                    and request details
	 * @param lang        the language ID used to retrieve the appropriate error
	 *                    message
	 */

	private void handleInvalidOpCode(UserRequestData userRequest, int lang) {
		userRequest.setUser_data(GlobalObject.errorList.get("5_" + lang));
		String errorMsg = GlobalObject.errorList.get("5_" + lang);
		logger.info("Get response for msisdn {}: {}", userRequest.getUser_msisdn(), errorMsg);
		userRequest.setOp_code(GlobalObject.OP_CODE_4);
		safelyPutToQueue(userRequest);
	}

	/**
	 * Safely puts the given user request into the data send queue. If the thread is
	 * interrupted while waiting to put, it logs the error and re-interrupts the
	 * thread.
	 *
	 * @param request the {@link UserRequestData} object to be added to the queue
	 */

	private void safelyPutToQueue(UserRequestData request) {
		try {
			GlobalObject.datasendque.put(request);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			logger.error("Interrupted while putting userRequest into queue: {}", e.getMessage(), e);
		}
	}

	/**
	 * Checks if the given user data contains a long or short USSD shortcode and
	 * attempts to retrieve the corresponding {@link ConClient} from the global
	 * client list.
	 *
	 * @param userData the incoming USSD string (e.g., *111#1000#), from which the
	 *                 shortcode is extracted
	 * @return the matching {@link ConClient} if found; otherwise, {@code null}
	 */

	private ConClient tryShortcodeFallback(String userData) {
		String t1;
		int test = userData.indexOf("*", 1);
		if (test > 1) {
			t1 = userData.substring(0, test) + "#";
			logger.info("{} shortcode now checking for validation", t1);
			return GlobalObject.clientList.get(t1);
		} else {
			test = userData.indexOf("#", 1);
			if (test > 1) {
				t1 = userData.substring(0, test) + "#";
				logger.info("{} shortcode now checking for validation", t1);
				return GlobalObject.clientList.get(t1);
			}
		}
		return null;
	}

	private String generateSessionId(String msisdn) {
		return msisdn + System.currentTimeMillis();
	}
}
