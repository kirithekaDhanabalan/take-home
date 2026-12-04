package com.takehome.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

interface IncomeShiftJpaRepository extends JpaRepository<IncomeShiftEntity, String> {
    Optional<IncomeShiftEntity> findByIdAndWorkerProfile_Id(String id, String workerProfileId);

    List<IncomeShiftEntity> findAllByWorkerProfile_IdAndWorkDateBetweenOrderByWorkDateDescIdAsc(
            String workerProfileId, LocalDate from, LocalDate to);

    boolean existsByWorkerProfile_Id(String workerProfileId);

    void deleteByIdAndWorkerProfile_Id(String id, String workerProfileId);
}
