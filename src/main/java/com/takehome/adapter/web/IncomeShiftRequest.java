package com.takehome.adapter.web;

import com.takehome.application.IncomeShiftService.ShiftValues;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record IncomeShiftRequest(
        @NotNull LocalDate workDate,
        LocalTime startTime,
        LocalTime endTime,
        @DecimalMin(value = "0.001") @DecimalMax(value = "24.000") @Digits(integer = 2, fraction = 3) BigDecimal workedHours,
        @DecimalMin(value = "0.0") @Digits(integer = 9, fraction = 3) BigDecimal distanceKm,
        @Size(max = 120) String platform,
        @NotNull @DecimalMin(value = "0.0") @DecimalMax(value = "100000.0000") @Digits(integer = 6, fraction = 4) BigDecimal baseEarnings,
        @NotNull @DecimalMin(value = "0.0") @DecimalMax(value = "100000.0000") @Digits(integer = 6, fraction = 4) BigDecimal incentives,
        @NotNull @DecimalMin(value = "0.0") @DecimalMax(value = "100000.0000") @Digits(integer = 6, fraction = 4) BigDecimal bonuses) {

    public IncomeShiftRequest {
        boolean hasStart = startTime != null;
        boolean hasEnd = endTime != null;
        if (hasStart != hasEnd) {
            throw new IllegalArgumentException("Start and end time must both be provided");
        }
        if (!hasStart && workedHours == null) {
            throw new IllegalArgumentException("Provide both start/end times or worked hours");
        }
        if (hasStart && workedHours != null) {
            throw new IllegalArgumentException("Provide start/end times or worked hours, not both");
        }
    }

    ShiftValues toValues() {
        return new ShiftValues(workDate, startTime, endTime, workedHours, distanceKm, platform,
                baseEarnings, incentives, bonuses);
    }
}
