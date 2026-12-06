package com.takehome.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncomeShiftTest {
    @Test
    void calculatesGrossFromBaseIncentivesAndBonuses() {
        IncomeShift shift = shift(new BigDecimal("100.00"), new BigDecimal("12.50"), new BigDecimal("7.50"));

        assertEquals(0, shift.grossEarnings().compareTo(new BigDecimal("120.00")));
        assertEquals(0, shift.grossPerHour().compareTo(new BigDecimal("60.0000")));
    }

    @Test
    void rejectsZeroHoursAndNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new IncomeShift(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now(), null, null, BigDecimal.ZERO, null, null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new IncomeShift(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now(), null, null, new BigDecimal("24.001"), null, null,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> shift(new BigDecimal("-0.01"), BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Test
    void calculatesTimeBasedDurationToThreeDecimalsAndHandlesOvernight() {
        assertEquals(new BigDecimal("8.000"), IncomeShift.calculateWorkedHours(LocalDate.of(2026, 1, 1),
                LocalTime.of(8, 0), LocalTime.of(16, 0)));
        assertEquals(new BigDecimal("4.500"), IncomeShift.calculateWorkedHours(LocalDate.of(2026, 1, 1),
                LocalTime.of(22, 0), LocalTime.of(2, 30)));
        assertEquals(new BigDecimal("0.001"), IncomeShift.calculateWorkedHours(LocalDate.of(2026, 1, 1),
                LocalTime.of(8, 0), LocalTime.of(8, 0, 2)));
    }

    private static IncomeShift shift(BigDecimal base, BigDecimal incentives, BigDecimal bonuses) {
        return new IncomeShift(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 1, 1),
                null, null, new BigDecimal("2.0"), null, null, base, incentives, bonuses);
    }
}
