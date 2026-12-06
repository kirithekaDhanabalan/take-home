package com.takehome.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.util.UUID;

public record IncomeShift(
        UUID id,
        UUID workerProfileId,
        LocalDate workDate,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal workedHours,
        BigDecimal distanceKm,
        String platform,
        BigDecimal baseEarnings,
        BigDecimal incentives,
        BigDecimal bonuses) {

    public IncomeShift {
        if (id == null || workerProfileId == null || workDate == null || workedHours == null
                || baseEarnings == null || incentives == null || bonuses == null) {
            throw new IllegalArgumentException("Required shift values are missing");
        }
        if ((startTime == null) != (endTime == null)) {
            throw new IllegalArgumentException("Start and end time must both be provided");
        }
        if (workedHours.signum() <= 0) {
            throw new IllegalArgumentException("Worked hours must be greater than zero");
        }
        if (workedHours.compareTo(BigDecimal.valueOf(24)) > 0) {
            throw new IllegalArgumentException("Worked hours must not exceed 24 per shift");
        }
        requireNonNegative(distanceKm, "Distance");
        requireNonNegative(baseEarnings, "Base earnings");
        requireNonNegative(incentives, "Incentives");
        requireNonNegative(bonuses, "Bonuses");
        if (platform != null) {
            platform = platform.trim();
            if (platform.isEmpty()) {
                platform = null;
            }
        }
    }

    public static BigDecimal calculateWorkedHours(LocalDate workDate, LocalTime startTime, LocalTime endTime) {
        if (workDate == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Work date, start time, and end time are required");
        }
        LocalDate endDate = endTime.isBefore(startTime) ? workDate.plusDays(1) : workDate;
        Duration duration = Duration.between(LocalDateTime.of(workDate, startTime), LocalDateTime.of(endDate, endTime));
        return BigDecimal.valueOf(duration.getSeconds()).divide(BigDecimal.valueOf(3600), 3, RoundingMode.HALF_UP);
    }

    public BigDecimal grossEarnings() {
        return baseEarnings.add(incentives).add(bonuses);
    }

    public BigDecimal grossPerHour() {
        return grossEarnings().divide(workedHours, 4, RoundingMode.HALF_UP);
    }

    public BigDecimal grossPerKm() {
        if (distanceKm == null || distanceKm.signum() == 0) {
            return null;
        }
        return grossEarnings().divide(distanceKm, 4, RoundingMode.HALF_UP);
    }

    private static void requireNonNegative(BigDecimal value, String field) {
        if (value != null && value.signum() < 0) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
    }
}
