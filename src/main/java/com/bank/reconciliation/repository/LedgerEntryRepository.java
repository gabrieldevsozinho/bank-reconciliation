package com.bank.reconciliation.repository;

import com.bank.reconciliation.entity.LedgerEntry;
import com.bank.reconciliation.enums.EntryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {

    List<LedgerEntry> findByStatus(EntryStatus status);

    Optional<LedgerEntry> findByReferenceId(String referenceId);

    List<LedgerEntry> findByEntryDateBetween(LocalDate startDate, LocalDate endDate);
}
