package com.takehome.adapter.web;

import com.takehome.domain.IncomeSummary;
import com.takehome.domain.PeriodGrouping;

import java.time.LocalDate;
import java.util.List;

public record IncomeSummaryResponse(
        LocalDate from,
        LocalDate to,
        PeriodGrouping grouping,
        String currency,
        List<PeriodIncomeResponse> periods) {

    static IncomeSummaryResponse from(IncomeSummary summary) {
        return new IncomeSummaryResponse(summary.from(), summary.to(), summary.grouping(), summary.currency(),
                summary.periods().stream().map(PeriodIncomeResponse::from).toList());
    }
}
