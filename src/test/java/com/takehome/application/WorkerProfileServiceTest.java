package com.takehome.application;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.IncomeShift;
import com.takehome.domain.WorkerProfile;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkerProfileServiceTest {
    @Test
    void permitsTimeZoneChangeButLocksCurrencyAfterFirstShift() {
        UUID workerId = UUID.randomUUID();
        WorkerProfile original = new WorkerProfile(workerId, "worker-subject", "USD", ZoneId.of("UTC"));
        WorkerProfileRepository profiles = new WorkerProfileRepository() {
            private WorkerProfile current = original;
            @Override public Optional<WorkerProfile> findBySubject(String subject) { return Optional.of(current); }
            @Override public Optional<WorkerProfile> findById(UUID id) { return Optional.of(current); }
            @Override public WorkerProfile save(WorkerProfile profile) { return current = profile; }
        };
        IncomeShiftRepository shifts = new IncomeShiftRepository() {
            @Override public IncomeShift save(IncomeShift shift) { return shift; }
            @Override public Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID profileId) { return Optional.empty(); }
            @Override public java.util.List<IncomeShift> findByWorkerAndDateRange(UUID profileId, java.time.LocalDate from, java.time.LocalDate to) { return java.util.List.of(); }
            @Override public boolean existsForWorker(UUID profileId) { return true; }
            @Override public void delete(IncomeShift shift) { }
        };
        WorkerProfileService service = new WorkerProfileService(profiles, shifts);

        WorkerProfile updated = service.save("worker-subject", "USD", "America/New_York");

        assertEquals(ZoneId.of("America/New_York"), updated.timeZone());
        assertThrows(CurrencyChangeNotAllowedException.class,
                () -> service.save("worker-subject", "EUR", "America/New_York"));
    }

    @Test
    void rejectsUnknownCurrencyAndTimeZone() {
        WorkerProfileRepository profiles = new EmptyProfiles();
        IncomeShiftRepository shifts = new EmptyShifts();
        WorkerProfileService service = new WorkerProfileService(profiles, shifts);
        assertThrows(IllegalArgumentException.class, () -> service.save("subject", "ZZZ", "UTC"));
        assertThrows(IllegalArgumentException.class, () -> service.save("subject", "USD", "not-a-zone"));
    }

    private static class EmptyProfiles implements WorkerProfileRepository {
        @Override public Optional<WorkerProfile> findBySubject(String subject) { return Optional.empty(); }
        @Override public Optional<WorkerProfile> findById(UUID id) { return Optional.empty(); }
        @Override public WorkerProfile save(WorkerProfile profile) { return profile; }
    }

    private static class EmptyShifts implements IncomeShiftRepository {
        @Override public IncomeShift save(IncomeShift shift) { return shift; }
        @Override public Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID workerProfileId) { return Optional.empty(); }
        @Override public java.util.List<IncomeShift> findByWorkerAndDateRange(UUID workerProfileId, java.time.LocalDate from, java.time.LocalDate to) { return java.util.List.of(); }
        @Override public boolean existsForWorker(UUID workerProfileId) { return false; }
        @Override public void delete(IncomeShift shift) { }
    }
}
