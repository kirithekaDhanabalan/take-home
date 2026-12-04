package com.takehome.adapter.web;

import com.takehome.domain.PeriodIncome;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PeriodIncomeResponse(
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

    static PeriodIncomeResponse from(PeriodIncome period) {
        return new PeriodIncomeResponse(period.periodStart(), period.periodEnd(), period.baseEarnings(),
                period.incentives(), period.bonuses(), period.grossEarnings(), period.workedHours(),
                period.distanceKm(), period.grossPerHour(), period.grossPerKm());
    }
}
