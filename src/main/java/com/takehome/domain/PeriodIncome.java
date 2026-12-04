package com.takehome.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PeriodIncome(
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal baseEarnings,
        BigDecimal incentives,
        BigDecimal bonuses,
        BigDecimal grossEarnings,
        BigDecimal workedHours,
        BigDecimal distanceKm,
        BigDecimal grossPerHour,
        BigDecimal grossPerKm) {
}
