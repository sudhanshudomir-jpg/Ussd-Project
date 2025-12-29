package com.telemune.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.telemune.entity.HttpSessionLogsEntity;

public interface HttpSessioLogsRepository extends JpaRepository<HttpSessionLogsEntity, Long>{

}
