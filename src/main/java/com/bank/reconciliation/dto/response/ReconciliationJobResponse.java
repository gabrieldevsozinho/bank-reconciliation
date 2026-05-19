package com.bank.reconciliation.dto.response;

import com.bank.reconciliation.entity.ReconciliationJob;
import com.bank.reconciliation.enums.JobStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReconciliationJobResponse(
        UUID id,
        JobStatus status,
        int totalEntries,
        int matched,
        int pending,
        int divergent,
        LocalDateTime startedAt,
        LocalDateTime finishedAt
) {
    public static ReconciliationJobResponse from(ReconciliationJob job) {
        return new ReconciliationJobResponse(
                job.getId(),
                job.getStatus(),
                job.getTotalEntries(),
                job.getMatched(),
                job.getPending(),
                job.getDivergent(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }
}
