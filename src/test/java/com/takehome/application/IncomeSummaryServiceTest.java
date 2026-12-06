package com.takehome.application;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.IncomeShift;
import com.takehome.domain.IncomeSummary;
import com.takehome.domain.PeriodGrouping;
import com.takehome.domain.WorkerProfile;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncomeSummaryServiceTest {
    private static final UUID WORKER_ID = UUID.randomUUID();
    private final WorkerProfileRepository profiles = new WorkerProfileRepository() {
        @Override public Optional<WorkerProfile> findBySubject(String subject) {
            return Optional.of(new WorkerProfile(WORKER_ID, subject, "USD", ZoneId.of("UTC")));
        }
        @Override public Optional<WorkerProfile> findById(UUID id) { return Optional.empty(); }
        @Override public WorkerProfile save(WorkerProfile profile) { return profile; }
    };

    @Test
    void createsMondayStartBucketsAndWeightedRates() {
        LocalDate monday = LocalDate.of(2026, 7, 6);
        IncomeShift withDistance = shift(monday, "100", "10", "10", "20", "2");
        IncomeShift withoutDistance = shift(monday.plusDays(1), "200", "0", "0", null, "3");
        IncomeShiftRepository repository = repository(List.of(withDistance, withoutDistance));
        IncomeSummaryService service = new IncomeSummaryService(profiles, repository);

        IncomeSummary summary = service.summarize("subject", monday, monday.plusDays(13), PeriodGrouping.WEEK);

        assertEquals(2, summary.periods().size());
        assertEquals(monday, summary.periods().getFirst().periodStart());
        assertEquals(monday.plusDays(6), summary.periods().getFirst().periodEnd());
        assertEquals(0, summary.periods().getFirst().grossEarnings().compareTo(new BigDecimal("320")));
        assertEquals(0, summary.periods().getFirst().grossPerHour().compareTo(new BigDecimal("64.0000")));
        assertEquals(0, summary.periods().getFirst().grossPerKm().compareTo(new BigDecimal("6.0000")));
        assertNull(summary.periods().get(1).grossPerHour());
        assertNull(summary.periods().get(1).grossPerKm());
    }

    @Test
    void rejectsReversedDateRange() {
        IncomeSummaryService service = new IncomeSummaryService(profiles, repository(List.of()));
        assertThrows(InvalidSummaryRangeException.class, () -> service.summarize("subject",
                LocalDate.of(2026, 7, 2), LocalDate.of(2026, 7, 1), PeriodGrouping.DAY));
    }

    private static IncomeShiftRepository repository(List<IncomeShift> values) {
        return new IncomeShiftRepository() {
            @Override public IncomeShift save(IncomeShift shift) { return shift; }
            @Override public Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID workerProfileId) { return Optional.empty(); }
            @Override public List<IncomeShift> findByWorkerAndDateRange(UUID workerProfileId, LocalDate from, LocalDate to) { return values; }
            @Override public boolean existsForWorker(UUID workerProfileId) { return !values.isEmpty(); }
            @Override public void delete(IncomeShift shift) { }
        };
    }

    private static IncomeShift shift(LocalDate date, String base, String incentive, String bonus, String km, String hours) {
        return new IncomeShift(UUID.randomUUID(), WORKER_ID, date, null, null, new BigDecimal(hours),
                km == null ? null : new BigDecimal(km), null, new BigDecimal(base),
                new BigDecimal(incentive), new BigDecimal(bonus));
    }
}
