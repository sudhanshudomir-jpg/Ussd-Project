package com.telemune.service;

import java.util.List;

import com.telemune.bean.ServiceCodesBean;
import com.telemune.bean.UrlDetailsWithUser;
import com.telemune.entity.UssdErrorCodes;

public interface CacheLoaderService {
	
	
	public List<UssdErrorCodes> getUssdErrorCodes();
	public List<UrlDetailsWithUser> getUrlBasedData();
	public List<ServiceCodesBean> loadUrlServiceCodes();
	

}
