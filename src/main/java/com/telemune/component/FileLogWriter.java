
package com.telemune.component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.telemune.bean.GlobalObject;
import com.telemune.bean.MsisdnDialogKey;
import com.telemune.bean.SessionLogBean;
import com.telemune.bean.UserRequestData;
import com.telemune.config.FileLogWritterConfig;

@Component
public class FileLogWriter {
	private static final Logger logger = LoggerFactory.getLogger(FileLogWriter.class);

	 @Value("${log.timeout}")
	 private int logTimeout; 
	
	@Autowired
	private FileLogWritterConfig logWritterConfig;

	@Async("fileWriteExecutor")
	public void logFinalStatus(UserRequestData data) {
		logger.info("[" + data.getUser_msisdn() + "] Inside logFinalStatus() *********************");
		logger.info("read timeout"+logTimeout);
		String msisdn = safeString(data.getUser_msisdn());
		String dialogId = safeString(data.getDialog_id());
		MsisdnDialogKey key = new MsisdnDialogKey(msisdn, dialogId);

		logger.info("[" + data.getUser_msisdn() + "] Processing for key (msisdn_dialogId): {}", key);

		SessionLogBean sessionLogBean;

		synchronized (key) {
			sessionLogBean = GlobalObject.aggregatedValuesMap.get(key);

			if (sessionLogBean == null) {
				Date sendingTime = new Date();
				String requestTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(sendingTime);
				String sendingTimeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(sendingTime);

				sessionLogBean = new SessionLogBean(msisdn, dialogId, data.getShort_code(), data.getUser_data(),
						requestTime, sendingTimeStr, data.getStatusCode());

				GlobalObject.aggregatedValuesMap.put(key, sessionLogBean);
			} else {
				sessionLogBean.setSessionInputs(sessionLogBean.getSessionInputs() + ";" + data.getUser_data());
				sessionLogBean.setHttpStatusCode(data.getStatusCode());
			}

			logger.info("[{}] Got Value [OpCode {}]: {}", msisdn, data.getOp_code(), sessionLogBean.toString());

			if (data.getOp_code() == 4 || data.getOp_code() == 11 || data.getOp_code() == 10) {
				// Cancel timeout task
				ScheduledFuture<?> oldTask = GlobalObject.timeoutTasks.get(key);
				if (oldTask != null && !oldTask.isDone()) {
					oldTask.cancel(true);
					 GlobalObject.executor.purge();
					logger.debug("Canceled previous timeout for key: {}", key);
				}

				// Final CSV log
				String responseTimeId = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
				sessionLogBean.setHttpStatusCode(data.getStatusCode());
				sessionLogBean.setEndTime(responseTimeId);

				logger.info("[{}] Final CSV Log [OpCode {}]: {}", msisdn, data.getOp_code(), sessionLogBean.toString());

				logWritterConfig.getFileLogWriter().writeLog(sessionLogBean.toString());
				logger.debug("Core pool size: {}", GlobalObject.executor.getCorePoolSize());
				logger.debug("Maximum pool size: {}", GlobalObject.executor.getMaximumPoolSize());
				logger.debug("Active thread count: {}", GlobalObject.executor.getActiveCount());
				logger.debug("Pool size (current threads in pool): {}", GlobalObject.executor.getPoolSize());
				logger.debug("Task count (ever scheduled): {}", GlobalObject.executor.getTaskCount());
				logger.debug("Completed task count: {}", GlobalObject.executor.getCompletedTaskCount());

				GlobalObject.aggregatedValuesMap.remove(key);
				GlobalObject.timeoutTasks.remove(key);
				
				if(key!=null) {
				logger.info("removing key from Global.mp"+key);
				GlobalObject.mp.remove(key); 
				}
				if (data.getOp_code() == 11) {
					return;
				} else {
					String updatedInput = sessionLogBean.getSessionInputs() + "," + data.getUser_data();
					sessionLogBean.setSessionInputs(updatedInput);
					return;
				}
			}

			// If not OpCode 4/11, start or restart timer
			makeLogTimer(data, sessionLogBean, key);
		}
	}

	@Async("logExecutor")
	public void makeLogTimer(UserRequestData data, SessionLogBean sessionLogBean, MsisdnDialogKey key) {
		synchronized (key) {
			ScheduledFuture<?> oldTask = GlobalObject.timeoutTasks.get(key);
			GlobalObject.timeoutTasks.remove(key);

			if (oldTask != null && !oldTask.isDone()) {
				oldTask.cancel(false);
				logger.debug("Canceled previous timeout for key: {}", key);
			}

			ScheduledFuture<?> newTask = GlobalObject.executor.schedule(() -> {
				try {
					String responseTimeId = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
					sessionLogBean.setEndTime(responseTimeId);
					sessionLogBean.setHttpStatusCode(data.getStatusCode());
//					logger.info("[{}] Timeout Received by {}  {}", data.getUser_msisdn(), Thread.currentThread().getName(), sessionLogBean.toString());

					logger.info("[{}] Timeout Received  {}", data.getUser_msisdn(), sessionLogBean.toString());
					logWritterConfig.getFileLogWriter().writeLog(sessionLogBean.toString());
					logger.debug("Core pool size: {}", GlobalObject.executor.getCorePoolSize());
					logger.debug("Maximum pool size: {}", GlobalObject.executor.getMaximumPoolSize());
					logger.debug("Active thread count: {}", GlobalObject.executor.getActiveCount());
					logger.debug("Pool size (current threads in pool): {}", GlobalObject.executor.getPoolSize());
					logger.debug("Task count (ever scheduled): {}", GlobalObject.executor.getTaskCount());
					logger.debug("Completed task count: {}", GlobalObject.executor.getCompletedTaskCount());
				} finally {
					GlobalObject.timeoutTasks.remove(key);
					GlobalObject.aggregatedValuesMap.remove(key);
					logger.info("removing key from Global.mp"+key);
					GlobalObject.mp.remove(key); 
					
					logger.debug("Removed timeout task for key after execution: {}", key);
				}
			}, logTimeout, TimeUnit.SECONDS);

			GlobalObject.timeoutTasks.put(key, newTask);
		}
	}

	private String safeString(Object obj) {
		return obj != null ? obj.toString() : "";
	}

//	@Async("fileWriteExecutor")
//	public void logFinalStatus(UserRequestData data) {
//		logger.info("[" + data.getUser_msisdn() + "] Inside logFinalStatus() *********************  ");
//
//		String msisdn = safeString(data.getUser_msisdn());
//		String dialogId = safeString(data.getDialog_id());
//		MsisdnDialogKey key = new MsisdnDialogKey(msisdn, dialogId);
//
//		logger.info("[" + data.getUser_msisdn() + "]Processing for key (msisdn_dialogId): {}", key);
//
//		// int httpStatus = httpStatusCode;
//
//		sessionLogBean = GlobalObject.aggregatedValuesMap.get(key);
//		if (sessionLogBean == null) {
//			Date sendingTime = new Date();
//
//			String requestTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(sendingTime);
//			String sendingTimeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(sendingTime);
//
//			sessionLogBean = new SessionLogBean(msisdn, dialogId, data.getShort_code(), data.getUser_data(),
//					requestTime, sendingTimeStr, data.getStatusCode());
//			GlobalObject.aggregatedValuesMap.put(key, sessionLogBean);
//		}
//
//		else {
//			sessionLogBean.setSessionInputs(sessionLogBean.getSessionInputs() + ";" + data.getUser_data());
//			sessionLogBean.setHttpStatusCode(data.getStatusCode());
//
//		}
//		logger.info("[{}]Got Value [OpCode " + data.getOp_code() + "]: {}", sessionLogBean.toString());
//		if (data.getOp_code() == 4 || data.getOp_code() == 11) {
//
//			/* ───────────────────── clean-up ───────────────────── */
//			ScheduledFuture<?> oldTask = GlobalObject.timeoutTasks.get(key);
//			if (oldTask != null && !oldTask.isDone()) {
//				oldTask.cancel(true);
//				logger.debug("Canceled previous timeout for key: {}", key);
//			}
//			/* ───────────────────── write CSV log (unchanged) ───────────────────── */
//			String responseTimeId = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
//			/*
//			 * String finalLog = String.join(",", msisdn, data.getUserInputs(),
//			 * interfaceType, dialogId, requestTime, responseTimeId,
//			 * String.valueOf(httpStatus));
//			 */
//			sessionLogBean.setHttpStatusCode(data.getStatusCode());
//			sessionLogBean.setEndTime(responseTimeId);
//			logger.info("[{}] Final CSV Log [OpCode " + data.getOp_code() + "]: {}", sessionLogBean.toString());
//
//			logWritterConfig.getFileLogWriter().writeLog(sessionLogBean.toString());
//
//			GlobalObject.aggregatedValuesMap.remove(key);
//			GlobalObject.timeoutTasks.remove(key);
//			if (data.getOp_code() == 11) {
//				return;
//			} else {
//				String updatedInput = sessionLogBean.getSessionInputs() + "," + data.getUser_data();
//				sessionLogBean.setSessionInputs(updatedInput);
//
//				return;
//			}
//
//		}
//
//		makeLogTimer(data, sessionLogBean, key);
//
//	}
//	

//
//	@Async("logExecutor")
//	public void makeLogTimer(UserRequestData data, SessionLogBean sessionLogBean, MsisdnDialogKey key) {
//		ScheduledFuture<?> oldTask = GlobalObject.timeoutTasks.get(key);
//		GlobalObject.timeoutTasks.remove(key);
//		if (oldTask != null && !oldTask.isDone()) {
//			oldTask.cancel(false);
//			logger.debug("Canceled previous timeout for key: {}", key);
//		}
//
//		 ScheduledFuture<?> newTask = GlobalObject.executor.schedule(() -> {
//		        try {
//		            String responseTimeId = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
//		            sessionLogBean.setEndTime(responseTimeId);
//		            sessionLogBean.setHttpStatusCode(data.getStatusCode());
//
//		            logger.info("[{}] Timeout Received  {}", data.getUser_msisdn(), sessionLogBean.toString());
//		            logWritterConfig.getFileLogWriter().writeLog(sessionLogBean.toString());
//
//		        } finally {
//		            GlobalObject.timeoutTasks.remove(key);
//		            logger.debug("Removed timeout task for key after execution: {}", key);
//		        }
//		    }, 31, TimeUnit.SECONDS);
//		GlobalObject.timeoutTasks.put(key, newTask);
//	}
//
	// Ensures null safety

}