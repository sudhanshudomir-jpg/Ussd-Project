package com.telemune.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.telemune.entity.ServiceCodes;

@Repository
public interface ServiceCodesRepository extends JpaRepository<ServiceCodes, Integer> {

//	@Query(nativeQuery = true, value = "select URL, HTTP_READ_TIMEOUT, CODE, SERVICE_NAME, ERROR_RESP from SERVICE_CODES")
//	public List<ServiceCodes> serviceCodesUrlData();

	@Query(nativeQuery = true, value = "SELECT URL, HTTP_READ_TIMEOUT, CODE, SERVICE_NAME, ERROR_RESP FROM SERVICE_CODES")
	public List<Object[]> serviceCodesUrlData();

	@Query(nativeQuery = true, value = "select USER_NAME,PASSWORD,b.INTERFACE_TYPE,b.URL,b.HTTP_READ_TIMEOUT,b.CODE,b.SERVICE_NAME,b.ERROR_RESP from adminuser a,SERVICE_CODES b where b.INTERFACE_TYPE='HTTP' and a.USER_ID=b.USER_ID")
	public List<Object[]> urlBasedData();

}
