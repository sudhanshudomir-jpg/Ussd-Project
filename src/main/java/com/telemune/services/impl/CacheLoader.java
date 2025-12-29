package com.telemune.services.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.telemune.bean.GlobalObject;
import com.telemune.bean.ServiceCodesBean;
import com.telemune.bean.UrlDetailsWithUser;
import com.telemune.entity.UssdErrorCodes;
import com.telemune.repo.ServiceCodesRepository;
import com.telemune.repo.UssdErrorCodesRepository;
import com.telemune.service.CacheLoaderService;

@Service
public class CacheLoader implements CacheLoaderService {
	private static final Logger logger = LoggerFactory.getLogger(CacheLoader.class);

	private final UssdErrorCodesRepository errorCodesRepository;
    private final ServiceCodesRepository serviceCodes;

	@Autowired
   public CacheLoader(UssdErrorCodesRepository errorCodesRepository,
                     ServiceCodesRepository serviceCodes) {
    this.errorCodesRepository = errorCodesRepository;
    this.serviceCodes = serviceCodes;
}
	
	public List<UssdErrorCodes> getUssdErrorCodes() {
	        logger.info("Inside getUssdErrorCodes() ===============");
	        List<UssdErrorCodes> errorCodeList=null;
	        try {
	             errorCodeList = errorCodesRepository.getAllErrorCodes();
	            HashMap<String, String> errorMap = new HashMap<>();

	            for (UssdErrorCodes code : errorCodeList) {
	                String key = code.getErrCode() + "_" + code.getLangId();
	                errorMap.put(key, code.getErrStr());
	            }

	           GlobalObject.updateErrorList(errorMap); 

	            logger.info("Total error messages loaded: {}", errorMap.size());
	            for (Map.Entry<String, String> entry : errorMap.entrySet()) {
	                logger.debug("errorList entry => Key: {}, Value: {}", entry.getKey(), entry.getValue());
	            }

	        } catch (Exception e) {
	            logger.error("Exception while loading USSD error codes: {}", e.getMessage(), e);
	        }
	        return errorCodeList;
	    }
	
	@Override
	public List<ServiceCodesBean> loadUrlServiceCodes() {
		logger.info("Inside loadUrlServiceCodes() ==================");
		List<ServiceCodesBean> serviceCodeUrlList = new ArrayList<>();

		try {
			List<Object[]> results = serviceCodes.serviceCodesUrlData();
			for (Object[] row : results) {
				ServiceCodesBean dto = new ServiceCodesBean((String) row[0], // URL
						(Integer) row[1], // HTTP_READ_TIMEOUT
						(String) row[2], // CODE
						(String) row[3], // SERVICE_NAME
						(String) row[4] // ERROR_RESP
				);
				serviceCodeUrlList.add(dto);
			}
		} catch (Exception e) {
			logger.error("Exception Inside loadUrlServiceCodes ===================  ", e);
		}
		return serviceCodeUrlList;
	}

//	select USER_NAME,PASSWORD,b.INTERFACE_TYPE,b.URL,b.HTTP_READ_TIMEOUT,b.CODE,b.SERVICE_NAME,b.ERROR_RESP from adminuser a,SERVICE_CODES b where b.INTERFACE_TYPE='HTTP' and a.USER_ID=b.USER_ID
	@Override
	public List<UrlDetailsWithUser> getUrlBasedData() {
		logger.info("Inside getUrlBasedData =============   ");
		List<UrlDetailsWithUser> listData = new ArrayList<>();
		List<Object[]> result = serviceCodes.urlBasedData(); // returns List<Object[]>
		try {
			for (Object[] row : result) {
				UrlDetailsWithUser data = new UrlDetailsWithUser((String) row[0], // USER_NAME
						(String) row[1], // PASSWORD
						(String) row[2], // INTERFACE_TYPE
						(String) row[3], // URL
						(Integer) row[4], // HTTP_READ_TIMEOUT
						(String) row[5], // CODE
						(String) row[6], // SERVICE_NAME
						(String) row[7] // ERROR_RESP
				);
				listData.add(data);
			}
			for (UrlDetailsWithUser userDetail : listData) {
				logger.debug("listdata =============== {}, {}, {}, {}, {}, {}, {}",
        userDetail.getCode(),
        userDetail.getUserName(),
        userDetail.getPassword(),
        userDetail.getInterfaceType(),
        userDetail.getServiceName(),
        userDetail.getErrorResp(),
        userDetail.getUrl());


			}
		} catch (Exception e) {
			logger.info("Exception occurred inside getUrlBasedData: {}", e.getMessage());

		}
		return listData;
	}

}
