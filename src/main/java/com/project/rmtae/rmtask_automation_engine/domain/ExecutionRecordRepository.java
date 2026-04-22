package com.project.rmtae.rmtask_automation_engine.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ExecutionRecordRepository extends JpaRepository<ExecutionRecord, Long> {

    List<ExecutionRecord> findTop100ByTenantIdOrderByCreatedAtDesc(String tenantId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update ExecutionRecord e
        set e.status = :targetStatus,
            e.finishedAt = :finishedAt,
            e.errorMessage = :errorMessage
        where e.id = :executionId and e.status = :expectedStatus
        """)
    int transitionStatus(@Param("executionId") Long executionId,
                         @Param("expectedStatus") ExecutionStatus expectedStatus,
                         @Param("targetStatus") ExecutionStatus targetStatus,
                         @Param("finishedAt") Instant finishedAt,
                         @Param("errorMessage") String errorMessage);
}

