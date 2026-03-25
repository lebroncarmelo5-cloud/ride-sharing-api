package com.ridesharing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync   // Enables @Async support throughout the app
public class AsyncConfig {

    @Bean(name = "dispatchExecutor")
    public Executor dispatchExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);      // Always 5 threads ready
        executor.setMaxPoolSize(20);      // Can burst up to 20 under load
        executor.setQueueCapacity(100);   // Queue up to 100 tasks if all 20 busy
        executor.setThreadNamePrefix("dispatch-");
        executor.initialize();
        return executor;
    }
}
