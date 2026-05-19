package com.bank.reconciliation.service;

import com.bank.reconciliation.dto.request.LedgerEntryRequest;
import com.bank.reconciliation.dto.request.StatementEntryRequest;
import com.bank.reconciliation.dto.response.LedgerEntryResponse;
import com.bank.reconciliation.dto.response.ReconciliationJobResponse;
import com.bank.reconciliation.dto.response.ReconciliationSummary;
import com.bank.reconciliation.entity.LedgerEntry;
import com.bank.reconciliation.entity.ReconciliationJob;
import com.bank.reconciliation.entity.StatementEntry;
import com.bank.reconciliation.enums.EntryStatus;
import com.bank.reconciliation.enums.JobStatus;
import com.bank.reconciliation.exception.ResourceNotFoundException;
import com.bank.reconciliation.repository.LedgerEntryRepository;
import com.bank.reconciliation.repository.ReconciliationJobRepository;
import com.bank.reconciliation.repository.StatementEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationService {

    private static final String RECONCILIATION_TOPIC = "reconciliation.completed";

    private final LedgerEntryRepository ledgerEntryRepository;
    private final StatementEntryRepository statementEntryRepository;
    private final ReconciliationJobRepository reconciliationJobRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Transactional
    public ReconciliationJobResponse reconcile(List<StatementEntryRequest> statements) {
        // 1. Create and save a new ReconciliationJob with PROCESSING status
        ReconciliationJob job = ReconciliationJob.builder()
                .status(JobStatus.PROCESSING)
                .startedAt(LocalDateTime.now())
                .build();
        job = reconciliationJobRepository.save(job);
        final UUID jobId = job.getId();

        // 2. Save all statement entries linked to this job
        List<StatementEntry> savedStatements = statements.stream()
                .map(req -> StatementEntry.builder()
                        .referenceId(req.referenceId())
                        .amount(req.amount())
                        .description(req.description())
                        .entryDate(req.entryDate())
                        .type(req.type())
                        .reconciliationId(jobId)
                        .build())
                .collect(Collectors.toList());
        statementEntryRepository.saveAll(savedStatements);

        // 3. Process each statement entry against ledger entries
        int matched = 0;
        int pending = 0;
        int divergent = 0;

        for (StatementEntry statement : savedStatements) {
            Optional<LedgerEntry> ledgerOpt = ledgerEntryRepository.findByReferenceId(statement.getReferenceId());

            if (ledgerOpt.isPresent()) {
                LedgerEntry ledger = ledgerOpt.get();
                if (ledger.getAmount().compareTo(statement.getAmount()) == 0) {
                    ledger.setStatus(EntryStatus.CONCILIADO);
                    matched++;
                } else {
                    ledger.setStatus(EntryStatus.DIVERGENTE);
                    divergent++;
                }
                ledgerEntryRepository.save(ledger);
            } else {
                pending++;
            }
        }

        // 4. Update the job with final counts and COMPLETED status
        job.setStatus(JobStatus.COMPLETED);
        job.setTotalEntries(savedStatements.size());
        job.setMatched(matched);
        job.setPending(pending);
        job.setDivergent(divergent);
        job.setFinishedAt(LocalDateTime.now());
        job = reconciliationJobRepository.save(job);

        // 5. Send Kafka event
        String message = "Reconciliation job completed: " + jobId;
        try {
            kafkaTemplate.send(RECONCILIATION_TOPIC, jobId.toString(), message);
            log.info("Kafka event sent for job: {}", jobId);
        } catch (Exception e) {
            log.warn("Failed to send Kafka event for job {}: {}", jobId, e.getMessage());
        }

        return ReconciliationJobResponse.from(job);
    }

    @Transactional(readOnly = true)
    public ReconciliationSummary getJobSummary(UUID jobId) {
        ReconciliationJob job = reconciliationJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("ReconciliationJob", jobId));

        String successRate = "0%";
        if (job.getTotalEntries() > 0) {
            BigDecimal rate = BigDecimal.valueOf(job.getMatched())
                    .divide(BigDecimal.valueOf(job.getTotalEntries()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            successRate = rate + "%";
        }

        return new ReconciliationSummary(
                job.getId(),
                job.getTotalEntries(),
                job.getMatched(),
                job.getPending(),
                job.getDivergent(),
                successRate
        );
    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getLedgerEntries(EntryStatus status) {
        List<LedgerEntry> entries;
        if (status != null) {
            entries = ledgerEntryRepository.findByStatus(status);
        } else {
            entries = ledgerEntryRepository.findAll();
        }
        return entries.stream()
                .map(LedgerEntryResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public LedgerEntryResponse addLedgerEntry(LedgerEntryRequest request) {
        LedgerEntry entry = LedgerEntry.builder()
                .referenceId(request.referenceId())
                .amount(request.amount())
                .description(request.description())
                .entryDate(request.entryDate())
                .type(request.type())
                .status(EntryStatus.PENDENTE)
                .build();
        entry = ledgerEntryRepository.save(entry);
        return LedgerEntryResponse.from(entry);
    }
}
