package com.takehome.application.port;

import com.takehome.domain.IncomeShift;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncomeShiftRepository {
    IncomeShift save(IncomeShift shift);

    Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID workerProfileId);

    List<IncomeShift> findByWorkerAndDateRange(UUID workerProfileId, LocalDate from, LocalDate to);

    boolean existsForWorker(UUID workerProfileId);

    void delete(IncomeShift shift);
}
