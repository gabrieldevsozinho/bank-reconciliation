package com.bank.reconciliation.repository;

import com.bank.reconciliation.entity.ReconciliationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReconciliationJobRepository extends JpaRepository<ReconciliationJob, UUID> {
}
