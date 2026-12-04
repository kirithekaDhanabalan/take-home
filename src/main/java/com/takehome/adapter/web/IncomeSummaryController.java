package com.takehome.adapter.web;

import com.takehome.application.IncomeSummaryService;
import com.takehome.domain.PeriodGrouping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/income/summary")
public class IncomeSummaryController {
    private final IncomeSummaryService summaries;

    public IncomeSummaryController(IncomeSummaryService summaries) {
        this.summaries = summaries;
    }

    @GetMapping
    IncomeSummaryResponse summarize(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam PeriodGrouping groupBy) {
        return IncomeSummaryResponse.from(summaries.summarize(jwt.getSubject(), from, to, groupBy));
    }
}
