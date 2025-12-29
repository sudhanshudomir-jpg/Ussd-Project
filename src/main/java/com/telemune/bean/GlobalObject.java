package com.telemune.bean;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public class GlobalObject {

	public static int TIMEOUT = -1;
	public static int MSGLENGTH = 0;
	public static int HTTP_READ_TIMEOUT = -1;
	public static int RELOADTIME = 25000;
	public static int lang = -1;
	public static int push_header_enable = 0;
	public static int pull_header_enable = 0;
	public static int encript_decript_flag = 0;
	public static ConcurrentMap<String, ConClient> clientList = new ConcurrentHashMap<>();
	public static Map<String, String> errorList = new HashMap<>();
	
	 public static void updateErrorList(Map<String, String> newList) {
	        errorList.clear();
	        errorList.putAll(newList);
	    }
	
	public static HashMap<String, RequestDataStore> pushReq = new HashMap<String, RequestDataStore>();
//	public static Map<String, RequestDataStore> mp = new ConcurrentHashMap<String, RequestDataStore>();

	public static ConcurrentMap<MsisdnDialogKey, RequestDataStore> mp = new ConcurrentHashMap<>();

	
	public static ArrayBlockingQueue datarecvque = new ArrayBlockingQueue(100000);
	public static ArrayBlockingQueue<UserRequestData> datasendque = new ArrayBlockingQueue<>(100000);
	public static  int IS_ENCRIPTION_DESCRIPTION_ENABLE = 1;
	public static final ConcurrentMap<MsisdnDialogKey, SessionLogBean> aggregatedValuesMap = new ConcurrentHashMap<>();
	public static final ConcurrentMap<MsisdnDialogKey, ScheduledFuture<?>> timeoutTasks = new ConcurrentHashMap<>();
	public static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
	public static ScheduledThreadPoolExecutor executor; 
	
	public static final int OP_CODE_1 = 1;
    public static final int OP_CODE_2 = 2;
    public static final int OP_CODE_6 = 6;
    public static final int OP_CODE_10 = 10;
    public static final int OP_CODE_4 = 4;
    public static final int OP_CODE_11 = 11;
    public static final int OP_CODE_7 = 7;
}
