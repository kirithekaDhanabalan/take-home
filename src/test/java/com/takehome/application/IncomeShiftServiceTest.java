package com.takehome.application;

import com.takehome.application.IncomeShiftService.ShiftValues;
import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.IncomeShift;
import com.takehome.domain.WorkerProfile;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncomeShiftServiceTest {
    private final UUID profileId = UUID.randomUUID();
    private final WorkerProfile profile = new WorkerProfile(profileId, "subject", "INR", ZoneId.of("Asia/Kolkata"));
    private final StoredShifts shifts = new StoredShifts();
    private final IncomeShiftService service = new IncomeShiftService(new SingleProfile(profile), shifts);

    @Test
    void createCalculatesAndStoresOvernightDurationAndTimes() {
        var values = new ShiftValues(LocalDate.of(2026, 12, 5), LocalTime.of(22, 0), LocalTime.of(2, 30),
                null, null, "Zomato", new BigDecimal("1000"), new BigDecimal("20"), new BigDecimal("10"));

        IncomeShift result = service.create("subject", values);

        assertEquals(new BigDecimal("4.500"), result.workedHours());
        assertEquals(LocalTime.of(22, 0), result.startTime());
        assertEquals(LocalTime.of(2, 30), result.endTime());
        assertEquals(new BigDecimal("1030"), result.grossEarnings());
    }

    @Test
    void rejectsShiftGrossAboveOneHundredThousandCurrencyUnits() {
        var values = new ShiftValues(LocalDate.of(2026, 12, 5), LocalTime.of(9, 0), LocalTime.of(10, 0),
                null, null, null, new BigDecimal("100000"), new BigDecimal("0.01"), BigDecimal.ZERO);

        assertThrows(ShiftGrossLimitExceededException.class, () -> service.create("subject", values));
        assertEquals(0, shifts.savedCount);
    }

    private record SingleProfile(WorkerProfile value) implements WorkerProfileRepository {
        @Override public Optional<WorkerProfile> findBySubject(String subject) {
            return value.subject().equals(subject) ? Optional.of(value) : Optional.empty();
        }
        @Override public Optional<WorkerProfile> findById(UUID id) {
            return value.id().equals(id) ? Optional.of(value) : Optional.empty();
        }
        @Override public WorkerProfile save(WorkerProfile profile) { return profile; }
    }

    private static final class StoredShifts implements IncomeShiftRepository {
        private int savedCount;
        @Override public IncomeShift save(IncomeShift shift) { savedCount++; return shift; }
        @Override public Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID workerProfileId) { return Optional.empty(); }
        @Override public List<IncomeShift> findByWorkerAndDateRange(UUID workerProfileId, LocalDate from, LocalDate to) { return List.of(); }
        @Override public boolean existsForWorker(UUID workerProfileId) { return savedCount > 0; }
        @Override public void delete(IncomeShift shift) { }
    }
}
