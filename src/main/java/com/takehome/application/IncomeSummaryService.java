package com.takehome.application;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.IncomeShift;
import com.takehome.domain.IncomeSummary;
import com.takehome.domain.PeriodGrouping;
import com.takehome.domain.PeriodIncome;
import com.takehome.domain.WorkerProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class IncomeSummaryService {
    private final WorkerProfileRepository profiles;
    private final IncomeShiftRepository shifts;

    public IncomeSummaryService(WorkerProfileRepository profiles, IncomeShiftRepository shifts) {
        this.profiles = profiles;
        this.shifts = shifts;
    }

    public IncomeSummary summarize(String subject, LocalDate from, LocalDate to, PeriodGrouping grouping) {
        if (from == null || to == null || grouping == null || from.isAfter(to)) {
            throw new InvalidSummaryRangeException();
        }
        WorkerProfile profile = profiles.findBySubject(subject).orElseThrow(WorkerProfileNotFoundException::new);
        Map<LocalDate, Bucket> buckets = new TreeMap<>();
        for (IncomeShift shift : shifts.findByWorkerAndDateRange(profile.id(), from, to)) {
            buckets.computeIfAbsent(periodStart(shift.workDate(), grouping), ignored -> new Bucket()).add(shift);
        }

        List<PeriodIncome> periods = new ArrayList<>();
        LocalDate start = periodStart(from, grouping);
        LocalDate last = periodStart(to, grouping);
        for (LocalDate bucketStart = start; !bucketStart.isAfter(last); bucketStart = next(bucketStart, grouping)) {
            Bucket bucket = buckets.getOrDefault(bucketStart, new Bucket());
            periods.add(bucket.toPeriod(bucketStart, periodEnd(bucketStart, grouping)));
        }
        return new IncomeSummary(from, to, grouping, profile.currency(), periods);
    }

    private static LocalDate periodStart(LocalDate date, PeriodGrouping grouping) {
        return switch (grouping) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
            case YEAR -> date.withDayOfYear(1);
        };
    }

    private static LocalDate next(LocalDate date, PeriodGrouping grouping) {
        return switch (grouping) {
            case DAY -> date.plusDays(1);
            case WEEK -> date.plusWeeks(1);
            case MONTH -> date.plusMonths(1);
            case YEAR -> date.plusYears(1);
        };
    }

    private static LocalDate periodEnd(LocalDate date, PeriodGrouping grouping) {
        return switch (grouping) {
            case DAY -> date;
            case WEEK -> date.plusDays(6);
            case MONTH -> date.plusMonths(1).minusDays(1);
            case YEAR -> date.plusYears(1).minusDays(1);
        };
    }

    private static final class Bucket {
        private BigDecimal base = BigDecimal.ZERO;
        private BigDecimal incentives = BigDecimal.ZERO;
        private BigDecimal bonuses = BigDecimal.ZERO;
        private BigDecimal gross = BigDecimal.ZERO;
        private BigDecimal hours = BigDecimal.ZERO;
        private BigDecimal distance = BigDecimal.ZERO;
        private BigDecimal distanceGross = BigDecimal.ZERO;

        void add(IncomeShift shift) {
            base = base.add(shift.baseEarnings());
            incentives = incentives.add(shift.incentives());
            bonuses = bonuses.add(shift.bonuses());
            gross = gross.add(shift.grossEarnings());
            hours = hours.add(shift.workedHours());
            if (shift.distanceKm() != null) {
                distance = distance.add(shift.distanceKm());
                distanceGross = distanceGross.add(shift.grossEarnings());
            }
        }

        PeriodIncome toPeriod(LocalDate start, LocalDate end) {
            return new PeriodIncome(start, end, base, incentives, bonuses, gross, hours, distance,
                    divide(gross, hours), divide(distanceGross, distance));
        }

        private static BigDecimal divide(BigDecimal numerator, BigDecimal denominator) {
            if (denominator.signum() == 0) {
                return null;
            }
            return numerator.divide(denominator, 4, java.math.RoundingMode.HALF_UP);
        }
    }
}
