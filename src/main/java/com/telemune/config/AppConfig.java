package com.telemune.config;

import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.telemune.bean.GlobalObject;

import reactor.netty.http.client.HttpClient;

@Configuration
@EnableAsync
public class AppConfig {

	@Autowired
	private RouterConfig routerConfig;
	

	
	@Bean
	public HttpClient httpClient() {
		return HttpClient.create();
	}

	@Bean
	public WebClient webClient() {
		return WebClient.create();
	}

	@Bean
	public RestTemplate restTemp() {
		return new RestTemplate();
	}
	
	@Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(routerConfig.getMinThread());
        executor.setMaxPoolSize(routerConfig.getMaxThread());
        executor.setQueueCapacity(1);      // Reduced to prevent congestion
        executor.setThreadNamePrefix("ProcessingThread-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        executor.setPrestartAllCoreThreads(true);
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        return executor;
    }


	@Bean(name = "fileWriteExecutor")
    public Executor postExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(routerConfig.getMinThread());
        executor.setMaxPoolSize(routerConfig.getMaxThread());
        executor.setQueueCapacity(1);      // Reduced to prevent congestion
        executor.setThreadNamePrefix("PostProcessorThread-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        executor.setPrestartAllCoreThreads(true);
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        return executor;
    }
	@Bean(name = "logExecutor")
	public ScheduledThreadPoolExecutor logExecutor() {
		GlobalObject.executor = new ScheduledThreadPoolExecutor(routerConfig.getLogMinThread());
        
		GlobalObject.executor.setMaximumPoolSize(routerConfig.getLogMaxThread());
		GlobalObject.executor.setKeepAliveTime(30, TimeUnit.SECONDS);
		GlobalObject.executor.allowCoreThreadTimeOut(true);
		GlobalObject.executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        
        return GlobalObject.executor;
    }	
}
