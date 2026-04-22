package com.project.rmtae.rmtask_automation_engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class RmTaskAutomationEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(RmTaskAutomationEngineApplication.class, args);
    }

}
