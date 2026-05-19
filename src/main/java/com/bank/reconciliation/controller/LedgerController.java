package com.bank.reconciliation.controller;

import com.bank.reconciliation.dto.request.LedgerEntryRequest;
import com.bank.reconciliation.dto.response.LedgerEntryResponse;
import com.bank.reconciliation.enums.EntryStatus;
import com.bank.reconciliation.service.ReconciliationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final ReconciliationService reconciliationService;

    @PostMapping
    public ResponseEntity<LedgerEntryResponse> addLedgerEntry(@Valid @RequestBody LedgerEntryRequest request) {
        LedgerEntryResponse response = reconciliationService.addLedgerEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<LedgerEntryResponse>> getLedgerEntries(
            @RequestParam(required = false) EntryStatus status) {
        List<LedgerEntryResponse> entries = reconciliationService.getLedgerEntries(status);
        return ResponseEntity.ok(entries);
    }
}
