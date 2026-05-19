package com.bank.reconciliation.entity;

import com.bank.reconciliation.enums.JobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationJob {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.PROCESSING;

    @Column(name = "total_entries")
    @Builder.Default
    private int totalEntries = 0;

    @Builder.Default
    private int matched = 0;

    @Builder.Default
    private int pending = 0;

    @Builder.Default
    private int divergent = 0;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @PrePersist
    public void prePersist() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = JobStatus.PROCESSING;
        }
    }
}
