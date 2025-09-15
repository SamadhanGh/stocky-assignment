
-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255),
    name VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Rewards table with idempotency
CREATE TABLE rewards (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) UNIQUE NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    quantity NUMERIC(18,6) NOT NULL CHECK (quantity > 0),
    reason VARCHAR(500),
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    metadata JSONB,
    is_reversal BOOLEAN DEFAULT FALSE,
    reversal_of_event_id VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_rewards_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_rewards_reversal FOREIGN KEY (reversal_of_event_id) REFERENCES rewards(event_id)
);

-- Price snapshots for historical pricing
CREATE TABLE price_snapshots (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    price NUMERIC(18,4) NOT NULL CHECK (price >= 0),
    snapshot_at TIMESTAMP WITH TIME ZONE NOT NULL,
    is_stale BOOLEAN DEFAULT FALSE,
    source VARCHAR(50) DEFAULT 'MOCK',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(symbol, snapshot_at)
);

-- Daily user portfolio valuations
CREATE TABLE daily_user_valuation (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    valuation_date DATE NOT NULL,
    total_inr_value NUMERIC(18,4) NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, valuation_date),
    CONSTRAINT fk_daily_valuation_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- User positions (aggregated holdings)
CREATE TABLE user_positions (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    total_quantity NUMERIC(18,6) NOT NULL DEFAULT 0,
    avg_cost_basis NUMERIC(18,4),
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, symbol),
    CONSTRAINT fk_user_positions_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Ledger accounts for double-entry bookkeeping
CREATE TABLE ledger_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_code VARCHAR(20) UNIQUE NOT NULL,
    account_name VARCHAR(255) NOT NULL,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
    parent_account_id BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_ledger_parent FOREIGN KEY (parent_account_id) REFERENCES ledger_accounts(id)
);

-- Ledger entries for double-entry transactions
CREATE TABLE ledger_entries (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(100) NOT NULL,
    account_id BIGINT NOT NULL,
    debit_amount NUMERIC(18,4) DEFAULT 0 CHECK (debit_amount >= 0),
    credit_amount NUMERIC(18,4) DEFAULT 0 CHECK (credit_amount >= 0),
    description TEXT,
    reference_type VARCHAR(50),
    reference_id VARCHAR(100),
    entry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_ledger_account FOREIGN KEY (account_id) REFERENCES ledger_accounts(id),
    CONSTRAINT chk_debit_or_credit CHECK ((debit_amount > 0 AND credit_amount = 0) OR (credit_amount > 0 AND debit_amount = 0))
);

-- Corporate actions (splits, mergers, delistings)
CREATE TABLE corporate_actions (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    action_type VARCHAR(20) NOT NULL CHECK (action_type IN ('SPLIT', 'MERGER', 'DELISTING', 'DIVIDEND')),
    action_date DATE NOT NULL,
    effective_date DATE NOT NULL,
    ratio_numerator NUMERIC(18,6),
    ratio_denominator NUMERIC(18,6),
    new_symbol VARCHAR(20),
    cash_component NUMERIC(18,4),
    description TEXT,
    processed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_rewards_user_timestamp ON rewards(user_id, timestamp);
CREATE INDEX idx_rewards_symbol ON rewards(symbol);
CREATE INDEX idx_rewards_event_date ON rewards(DATE(timestamp));
CREATE INDEX idx_price_snapshots_symbol_date ON price_snapshots(symbol, snapshot_at DESC);
CREATE INDEX idx_user_positions_user ON user_positions(user_id);
CREATE INDEX idx_ledger_entries_transaction ON ledger_entries(transaction_id);
CREATE INDEX idx_ledger_entries_reference ON ledger_entries(reference_type, reference_id);
CREATE INDEX idx_corporate_actions_symbol_date ON corporate_actions(symbol, effective_date);

-- Insert default ledger accounts
INSERT INTO ledger_accounts (account_code, account_name, account_type) VALUES
('1000', 'Assets', 'ASSET'),
('1100', 'Stock Holdings', 'ASSET'),
('2000', 'Liabilities', 'LIABILITY'),
('3000', 'Equity', 'EQUITY'),
('3100', 'Retained Earnings', 'EQUITY'),
('4000', 'Revenue', 'REVENUE'),
('4100', 'Stock Rewards Revenue', 'REVENUE');