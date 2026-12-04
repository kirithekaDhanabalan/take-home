CREATE TABLE worker_profile (
    id VARCHAR(36) NOT NULL,
    oidc_subject VARCHAR(128) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    time_zone VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_worker_profile_oidc_subject UNIQUE (oidc_subject)
);

CREATE TABLE income_shift (
    id VARCHAR(36) NOT NULL,
    worker_profile_id VARCHAR(36) NOT NULL,
    work_date DATE NOT NULL,
    worked_hours DECIMAL(10, 3) NOT NULL,
    distance_km DECIMAL(12, 3) NULL,
    platform VARCHAR(120) NULL,
    base_earnings DECIMAL(19, 4) NOT NULL,
    incentives DECIMAL(19, 4) NOT NULL DEFAULT 0,
    bonuses DECIMAL(19, 4) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_income_shift_worker_profile FOREIGN KEY (worker_profile_id)
        REFERENCES worker_profile (id) ON DELETE CASCADE,
    CONSTRAINT chk_income_shift_worked_hours CHECK (worked_hours > 0),
    CONSTRAINT chk_income_shift_distance CHECK (distance_km IS NULL OR distance_km >= 0),
    CONSTRAINT chk_income_shift_base CHECK (base_earnings >= 0),
    CONSTRAINT chk_income_shift_incentives CHECK (incentives >= 0),
    CONSTRAINT chk_income_shift_bonuses CHECK (bonuses >= 0),
    INDEX idx_income_shift_worker_date (worker_profile_id, work_date)
);
