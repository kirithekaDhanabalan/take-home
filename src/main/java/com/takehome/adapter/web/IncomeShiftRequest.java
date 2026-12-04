package com.takehome.adapter.web;

import com.takehome.application.IncomeShiftService.ShiftValues;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IncomeShiftRequest(
        @NotNull LocalDate workDate,
        @NotNull @DecimalMin(value = "0.001") @Digits(integer = 7, fraction = 3) BigDecimal workedHours,
        @DecimalMin(value = "0.0") @Digits(integer = 9, fraction = 3) BigDecimal distanceKm,
        @Size(max = 120) String platform,
        @NotNull @DecimalMin(value = "0.0") @Digits(integer = 15, fraction = 4) BigDecimal baseEarnings,
        @NotNull @DecimalMin(value = "0.0") @Digits(integer = 15, fraction = 4) BigDecimal incentives,
        @NotNull @DecimalMin(value = "0.0") @Digits(integer = 15, fraction = 4) BigDecimal bonuses) {

    ShiftValues toValues() {
        return new ShiftValues(workDate, workedHours, distanceKm, platform,
                baseEarnings, incentives, bonuses);
    }
}
