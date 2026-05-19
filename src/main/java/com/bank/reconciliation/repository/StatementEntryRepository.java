package com.bank.reconciliation.repository;

import com.bank.reconciliation.entity.StatementEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StatementEntryRepository extends JpaRepository<StatementEntry, UUID> {

    List<StatementEntry> findByReconciliationId(UUID reconciliationId);

    Optional<StatementEntry> findByReferenceId(String referenceId);
}
