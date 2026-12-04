package com.takehome.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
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
                LocalDate.now(), BigDecimal.ZERO, null, null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> shift(new BigDecimal("-0.01"), BigDecimal.ZERO, BigDecimal.ZERO));
    }

    private static IncomeShift shift(BigDecimal base, BigDecimal incentives, BigDecimal bonuses) {
        return new IncomeShift(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 1, 1),
                new BigDecimal("2.0"), null, null, base, incentives, bonuses);
    }
}
