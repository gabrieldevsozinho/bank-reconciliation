package com.bank.reconciliation.dto.response;

import com.bank.reconciliation.entity.LedgerEntry;
import com.bank.reconciliation.enums.EntryStatus;
import com.bank.reconciliation.enums.EntryType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LedgerEntryResponse(
        UUID id,
        String referenceId,
        BigDecimal amount,
        String description,
        LocalDate entryDate,
        EntryType type,
        EntryStatus status,
        LocalDateTime createdAt
) {
    public static LedgerEntryResponse from(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getReferenceId(),
                entry.getAmount(),
                entry.getDescription(),
                entry.getEntryDate(),
                entry.getType(),
                entry.getStatus(),
                entry.getCreatedAt()
        );
    }
}
