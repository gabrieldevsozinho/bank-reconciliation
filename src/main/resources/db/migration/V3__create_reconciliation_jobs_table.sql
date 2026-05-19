CREATE TABLE reconciliation_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',
    total_entries INT DEFAULT 0,
    matched INT DEFAULT 0,
    pending INT DEFAULT 0,
    divergent INT DEFAULT 0,
    started_at TIMESTAMP DEFAULT NOW(),
    finished_at TIMESTAMP
);
