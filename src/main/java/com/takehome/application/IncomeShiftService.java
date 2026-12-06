package com.takehome.application;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.IncomeShift;
import com.takehome.domain.WorkerProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class IncomeShiftService {
    private static final BigDecimal SHIFT_GROSS_LIMIT = new BigDecimal("100000");
    private final WorkerProfileRepository profiles;
    private final IncomeShiftRepository shifts;

    public IncomeShiftService(WorkerProfileRepository profiles, IncomeShiftRepository shifts) {
        this.profiles = profiles;
        this.shifts = shifts;
    }

    public IncomeShift create(String subject, ShiftValues values) {
        WorkerProfile profile = requireProfile(subject);
        validateGrossLimit(values);
        return shifts.save(toShift(UUID.randomUUID(), profile.id(), values));
    }

    @Transactional(readOnly = true)
    public IncomeShift get(String subject, UUID shiftId) {
        WorkerProfile profile = requireProfile(subject);
        return shifts.findByIdAndWorker(shiftId, profile.id()).orElseThrow(ShiftNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public List<IncomeShift> list(String subject, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidSummaryRangeException();
        }
        WorkerProfile profile = requireProfile(subject);
        return shifts.findByWorkerAndDateRange(profile.id(), from, to);
    }

    public IncomeShift update(String subject, UUID shiftId, ShiftValues values) {
        WorkerProfile profile = requireProfile(subject);
        validateGrossLimit(values);
        shifts.findByIdAndWorker(shiftId, profile.id()).orElseThrow(ShiftNotFoundException::new);
        return shifts.save(toShift(shiftId, profile.id(), values));
    }

    public void delete(String subject, UUID shiftId) {
        WorkerProfile profile = requireProfile(subject);
        IncomeShift shift = shifts.findByIdAndWorker(shiftId, profile.id()).orElseThrow(ShiftNotFoundException::new);
        shifts.delete(shift);
    }

    private WorkerProfile requireProfile(String subject) {
        return profiles.findBySubject(subject).orElseThrow(WorkerProfileNotFoundException::new);
    }

    private static IncomeShift toShift(UUID id, UUID workerId, ShiftValues values) {
        BigDecimal workedHours = values.startTime() != null
                ? IncomeShift.calculateWorkedHours(values.workDate(), values.startTime(), values.endTime())
                : values.workedHours();
        return new IncomeShift(id, workerId, values.workDate(), values.startTime(), values.endTime(), workedHours, values.distanceKm(),
                values.platform(), values.baseEarnings(), values.incentives(), values.bonuses());
    }

    private static void validateGrossLimit(ShiftValues values) {
        BigDecimal gross = values.baseEarnings().add(values.incentives()).add(values.bonuses());
        if (gross.compareTo(SHIFT_GROSS_LIMIT) > 0) {
            throw new ShiftGrossLimitExceededException();
        }
    }

    public record ShiftValues(
            LocalDate workDate,
            LocalTime startTime,
            LocalTime endTime,
            BigDecimal workedHours,
            BigDecimal distanceKm,
            String platform,
            BigDecimal baseEarnings,
            BigDecimal incentives,
            BigDecimal bonuses) {
    }
}
