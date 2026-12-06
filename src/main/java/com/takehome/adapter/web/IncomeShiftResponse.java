package com.takehome.adapter.web;

import com.takehome.domain.IncomeShift;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record IncomeShiftResponse(
        UUID id,
        LocalDate workDate,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal workedHours,
        BigDecimal distanceKm,
        String platform,
        BigDecimal baseEarnings,
        BigDecimal incentives,
        BigDecimal bonuses,
        BigDecimal grossEarnings,
        BigDecimal grossPerHour,
        BigDecimal grossPerKm,
        String currency) {

    static IncomeShiftResponse from(IncomeShift shift, String currency) {
        return new IncomeShiftResponse(shift.id(), shift.workDate(), shift.startTime(), shift.endTime(), shift.workedHours(), shift.distanceKm(),
                shift.platform(), shift.baseEarnings(), shift.incentives(), shift.bonuses(),
                shift.grossEarnings(), shift.grossPerHour(), shift.grossPerKm(), currency);
    }
}
