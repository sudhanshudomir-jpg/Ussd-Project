package com.telemune.services.impl;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class DataProcessingService {
    private static final Logger logger = LoggerFactory.getLogger(DataProcessingService.class);

    @Async
    public void processDataAsync(Object dataObject) {
        // Process data in a separate thread
       logger.info("Processing data: " + dataObject + " in thread: " + Thread.currentThread().getName());
    }
}
