package com.project.rmtae.rmtask_automation_engine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "automationExecutor")
    Executor automationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);
        executor.setMaxPoolSize(64);
        executor.setQueueCapacity(2_000);
        executor.setThreadNamePrefix("automation-");
        executor.setTaskDecorator(tenantAwareTaskDecorator());
        executor.initialize();
        return executor;
    }

    @Bean
    TaskDecorator tenantAwareTaskDecorator() {
        return runnable -> {
            String tenantId = TenantContext.getTenantId().orElse(null);
            return () -> {
                try {
                    if (tenantId != null) {
                        TenantContext.setTenantId(tenantId);
                    }
                    runnable.run();
                } finally {
                    TenantContext.clear();
                }
            };
        };
    }
}

