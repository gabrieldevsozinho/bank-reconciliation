package com.bank.reconciliation.dto.response;

import java.util.UUID;

public record ReconciliationSummary(
        UUID jobId,
        int totalEntries,
        int matched,
        int pending,
        int divergent,
        String successRate
) {
}
