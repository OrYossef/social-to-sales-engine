package com.dreamisland.socialsales.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Event processing runs on virtual threads, off the webhook request thread. See docs/decisions/002.
 */
@Configuration
public class AsyncConfig {

    public static final String EVENT_EXECUTOR = "eventProcessingExecutor";

    @Bean(name = EVENT_EXECUTOR, destroyMethod = "close")
    public ExecutorService eventProcessingExecutor() {
        return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("event-", 0).factory());
    }
}
