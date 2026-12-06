package com.takehome.adapter.persistence;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.domain.IncomeShift;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class JpaIncomeShiftRepository implements IncomeShiftRepository {
    private final IncomeShiftJpaRepository repository;
    private final WorkerProfileJpaRepository profiles;

    JpaIncomeShiftRepository(IncomeShiftJpaRepository repository, WorkerProfileJpaRepository profiles) {
        this.repository = repository;
        this.profiles = profiles;
    }

    @Override
    public IncomeShift save(IncomeShift shift) {
        IncomeShiftEntity entity = repository.findById(shift.id().toString()).orElseGet(IncomeShiftEntity::new);
        entity.id = shift.id().toString();
        entity.workerProfile = profiles.getReferenceById(shift.workerProfileId().toString());
        entity.workDate = shift.workDate();
        entity.startTime = shift.startTime();
        entity.endTime = shift.endTime();
        entity.workedHours = shift.workedHours();
        entity.distanceKm = shift.distanceKm();
        entity.platform = shift.platform();
        entity.baseEarnings = shift.baseEarnings();
        entity.incentives = shift.incentives();
        entity.bonuses = shift.bonuses();
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<IncomeShift> findByIdAndWorker(UUID shiftId, UUID workerProfileId) {
        return repository.findByIdAndWorkerProfile_Id(shiftId.toString(), workerProfileId.toString())
                .map(JpaIncomeShiftRepository::toDomain);
    }

    @Override
    public List<IncomeShift> findByWorkerAndDateRange(UUID workerProfileId, LocalDate from, LocalDate to) {
        return repository.findAllByWorkerProfile_IdAndWorkDateBetweenOrderByWorkDateDescIdAsc(
                workerProfileId.toString(), from, to).stream().map(JpaIncomeShiftRepository::toDomain).toList();
    }

    @Override
    public boolean existsForWorker(UUID workerProfileId) {
        return repository.existsByWorkerProfile_Id(workerProfileId.toString());
    }

    @Override
    @Transactional
    public void delete(IncomeShift shift) {
        repository.deleteByIdAndWorkerProfile_Id(shift.id().toString(), shift.workerProfileId().toString());
    }

    private static IncomeShift toDomain(IncomeShiftEntity entity) {
        return new IncomeShift(UUID.fromString(entity.id), UUID.fromString(entity.workerProfile.id), entity.workDate,
                entity.startTime, entity.endTime, entity.workedHours, entity.distanceKm, entity.platform, entity.baseEarnings,
                entity.incentives, entity.bonuses);
    }
}
