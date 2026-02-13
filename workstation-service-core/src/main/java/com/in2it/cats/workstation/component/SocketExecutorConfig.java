package com.in2it.cats.workstation.component;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class SocketExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService socketScheduler() {
        // Scheduler ONLY triggers jobs
        return Executors.newScheduledThreadPool(10);
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService esExecutor() {
        // Blocking ES / DB calls
        return Executors.newFixedThreadPool(20);
    }
}
