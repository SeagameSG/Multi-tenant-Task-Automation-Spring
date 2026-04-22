package com.project.rmtae.rmtask_automation_engine.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    List<Workflow> findByTenantIdOrderByCreatedAtDesc(String tenantId);

    List<Workflow> findByTenantIdAndWebhookPathAndEnabledTrue(String tenantId, String webhookPath);
}

