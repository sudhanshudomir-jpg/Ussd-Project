package com.telemune.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.telemune.bean.UssdErrorCodeId;
import com.telemune.entity.UssdErrorCodes;


@Repository
public interface UssdErrorCodesRepository extends JpaRepository<UssdErrorCodes, UssdErrorCodeId> {
	
	
	@Query(nativeQuery = true, value="select ERR_CODE, ERR_STR, LANG_ID from USSD_ERROR_CODE")
	public List<UssdErrorCodes> getAllErrorCodes();

}
