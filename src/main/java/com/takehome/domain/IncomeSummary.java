package com.takehome.domain;

import java.time.LocalDate;
import java.util.List;

public record IncomeSummary(
        LocalDate from,
        LocalDate to,
        PeriodGrouping grouping,
        String currency,
        List<PeriodIncome> periods) {
    public IncomeSummary {
        periods = List.copyOf(periods);
    }
}
