package com.bank.reconciliation.controller;

import com.bank.reconciliation.dto.request.StatementEntryRequest;
import com.bank.reconciliation.dto.response.LedgerEntryResponse;
import com.bank.reconciliation.dto.response.ReconciliationJobResponse;
import com.bank.reconciliation.dto.response.ReconciliationSummary;
import com.bank.reconciliation.entity.LedgerEntry;
import com.bank.reconciliation.entity.StatementEntry;
import com.bank.reconciliation.exception.ResourceNotFoundException;
import com.bank.reconciliation.repository.LedgerEntryRepository;
import com.bank.reconciliation.repository.StatementEntryRepository;
import com.bank.reconciliation.service.ReconciliationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationService reconciliationService;
    private final StatementEntryRepository statementEntryRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    @PostMapping("/process")
    public ResponseEntity<ReconciliationJobResponse> processReconciliation(
            @Valid @RequestBody List<StatementEntryRequest> statements) {
        ReconciliationJobResponse response = reconciliationService.reconcile(statements);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ReconciliationSummary> getJobSummary(@PathVariable UUID id) {
        ReconciliationSummary summary = reconciliationService.getJobSummary(id);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/jobs/{id}/ledger")
    public ResponseEntity<List<LedgerEntryResponse>> getLedgerEntriesForJob(@PathVariable UUID id) {
        // Fetch all statement entries for this reconciliation job
        List<StatementEntry> statementEntries = statementEntryRepository.findByReconciliationId(id);
        if (statementEntries.isEmpty()) {
            throw new ResourceNotFoundException("ReconciliationJob", id);
        }

        // Collect all reference IDs from those statement entries
        List<String> referenceIds = statementEntries.stream()
                .map(StatementEntry::getReferenceId)
                .collect(Collectors.toList());

        // Find the matching ledger entries
        List<LedgerEntryResponse> ledgerEntries = referenceIds.stream()
                .map(refId -> ledgerEntryRepository.findByReferenceId(refId))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(LedgerEntryResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ledgerEntries);
    }
}
