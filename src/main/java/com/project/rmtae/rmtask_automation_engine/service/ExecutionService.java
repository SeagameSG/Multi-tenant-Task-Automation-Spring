package com.project.rmtae.rmtask_automation_engine.service;

import tools.jackson.databind.json.JsonMapper;
import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecordRepository;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class ExecutionService {

    private final ExecutionRecordRepository executionRecordRepository;
    private final JsonMapper objectMapper;

    public ExecutionService(ExecutionRecordRepository executionRecordRepository, JsonMapper objectMapper) {
        this.executionRecordRepository = executionRecordRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ExecutionRecord createQueued(String tenantId, Long workflowId, Map<String, Object> payload) {
        ExecutionRecord record = new ExecutionRecord();
        record.setTenantId(tenantId);
        record.setWorkflowId(workflowId);
        record.setStatus(ExecutionStatus.QUEUED);
        record.setPayloadJson(writeJson(payload));
        return executionRecordRepository.save(record);
    }

    @Transactional
    public boolean markRunning(Long executionId) {
        return executionRecordRepository.transitionStatus(
            executionId,
            ExecutionStatus.QUEUED,
            ExecutionStatus.RUNNING,
            null,
            null) > 0;
    }

    @Transactional
    public boolean markSuccess(Long executionId) {
        return executionRecordRepository.transitionStatus(
            executionId,
            ExecutionStatus.RUNNING,
            ExecutionStatus.SUCCESS,
            Instant.now(),
            null) > 0;
    }

    @Transactional
    public boolean markFailed(Long executionId, String error) {
        Instant finishedAt = Instant.now();
        int updated = executionRecordRepository.transitionStatus(
            executionId,
            ExecutionStatus.RUNNING,
            ExecutionStatus.FAILED,
            finishedAt,
            error);
        if (updated > 0) {
            return true;
        }
        return executionRecordRepository.transitionStatus(
            executionId,
            ExecutionStatus.QUEUED,
            ExecutionStatus.FAILED,
            finishedAt,
            error) > 0;
    }

    @Transactional(readOnly = true)
    public List<ExecutionRecord> listCurrentTenant() {
        return executionRecordRepository.findTop100ByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @Transactional(readOnly = true)
    public List<ExecutionRecord> listByTenant(String tenantId) {
        return executionRecordRepository.findTop100ByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    private String writeJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Payload cannot be serialized", exception);
        }
    }
}

