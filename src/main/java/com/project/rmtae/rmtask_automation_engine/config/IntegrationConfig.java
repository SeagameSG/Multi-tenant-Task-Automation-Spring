package com.project.rmtae.rmtask_automation_engine.config;

import com.project.rmtae.rmtask_automation_engine.service.AutomationDispatchService;
import com.project.rmtae.rmtask_automation_engine.service.TriggerRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.ExecutorChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessageChannel;

import java.util.concurrent.Executor;

@Configuration
public class IntegrationConfig {

    @Bean
    MessageChannel triggerInputChannel(Executor automationExecutor) {
        return new ExecutorChannel(automationExecutor);
    }

    @Bean
    IntegrationFlow triggerDispatchFlow(MessageChannel triggerInputChannel, AutomationDispatchService dispatchService) {
        return IntegrationFlow.from(triggerInputChannel)
            .handle(TriggerRequest.class, (payload, headers) -> {
                dispatchService.dispatch(payload);
                return null;
            })
            .get();
    }
}

