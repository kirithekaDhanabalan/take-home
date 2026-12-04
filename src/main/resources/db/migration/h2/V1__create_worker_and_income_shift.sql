CREATE TABLE worker_profile (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    oidc_subject VARCHAR(128) NOT NULL UNIQUE,
    currency VARCHAR(3) NOT NULL,
    time_zone VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE income_shift (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    worker_profile_id VARCHAR(36) NOT NULL,
    work_date DATE NOT NULL,
    worked_hours DECIMAL(10, 3) NOT NULL,
    distance_km DECIMAL(12, 3),
    platform VARCHAR(120),
    base_earnings DECIMAL(19, 4) NOT NULL,
    incentives DECIMAL(19, 4) NOT NULL DEFAULT 0,
    bonuses DECIMAL(19, 4) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_income_shift_worker_profile FOREIGN KEY (worker_profile_id)
        REFERENCES worker_profile (id) ON DELETE CASCADE,
    CONSTRAINT chk_income_shift_worked_hours CHECK (worked_hours > 0),
    CONSTRAINT chk_income_shift_distance CHECK (distance_km IS NULL OR distance_km >= 0),
    CONSTRAINT chk_income_shift_base CHECK (base_earnings >= 0),
    CONSTRAINT chk_income_shift_incentives CHECK (incentives >= 0),
    CONSTRAINT chk_income_shift_bonuses CHECK (bonuses >= 0)
);

CREATE INDEX idx_income_shift_worker_date ON income_shift (worker_profile_id, work_date);
