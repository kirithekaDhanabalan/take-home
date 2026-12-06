package com.takehome.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "income_shift")
class IncomeShiftEntity {
    @Id
    @Column(length = 36, nullable = false)
    String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_profile_id", nullable = false)
    WorkerProfileEntity workerProfile;

    @Column(name = "work_date", nullable = false)
    LocalDate workDate;

    @Column(name = "start_time")
    LocalTime startTime;

    @Column(name = "end_time")
    LocalTime endTime;

    @Column(name = "worked_hours", nullable = false, precision = 10, scale = 3)
    BigDecimal workedHours;

    @Column(name = "distance_km", precision = 12, scale = 3)
    BigDecimal distanceKm;

    @Column(length = 120)
    String platform;

    @Column(name = "base_earnings", nullable = false, precision = 19, scale = 4)
    BigDecimal baseEarnings;

    @Column(nullable = false, precision = 19, scale = 4)
    BigDecimal incentives;

    @Column(nullable = false, precision = 19, scale = 4)
    BigDecimal bonuses;

    protected IncomeShiftEntity() {
    }
}
