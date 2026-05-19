CREATE TABLE statement_entries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_id VARCHAR(100) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    description VARCHAR(255),
    entry_date DATE NOT NULL,
    type VARCHAR(20) NOT NULL,
    reconciliation_id UUID,
    created_at TIMESTAMP DEFAULT NOW()
);
