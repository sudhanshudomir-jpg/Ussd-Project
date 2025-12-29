package com.telemune.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.telemune.entity.AdminUser;

@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, Integer> {

	@Query(nativeQuery = true, value = "select count(1) from adminuser where USER_NAME =:userName and PASSWORD =:password")
	public int findByUserNameAndPassword(String userName, String password);

	 @Query(
		        nativeQuery = true,
		        value = "SELECT COUNT(1) FROM USSD_USERS WHERE USER_NAME = :userName AND PASSWORD = :password"
		    )
		    Integer findByUserNameAndPasswordPull(@Param("userName") String userName,
		                                          @Param("password") String password);
}
