package com.bank.reconciliation.dto.request;

import com.bank.reconciliation.enums.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StatementEntryRequest(
        @NotBlank(message = "referenceId is required")
        String referenceId,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        BigDecimal amount,

        String description,

        @NotNull(message = "entryDate is required")
        LocalDate entryDate,

        @NotNull(message = "type is required")
        EntryType type
) {
}
