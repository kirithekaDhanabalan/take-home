package com.takehome.adapter.persistence;

import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.WorkerProfile;
import org.springframework.stereotype.Repository;

import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

@Repository
class JpaWorkerProfileRepository implements WorkerProfileRepository {
    private final WorkerProfileJpaRepository repository;

    JpaWorkerProfileRepository(WorkerProfileJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<WorkerProfile> findBySubject(String subject) {
        return repository.findByOidcSubject(subject).map(JpaWorkerProfileRepository::toDomain);
    }

    @Override
    public Optional<WorkerProfile> findById(UUID id) {
        return repository.findById(id.toString()).map(JpaWorkerProfileRepository::toDomain);
    }

    @Override
    public WorkerProfile save(WorkerProfile profile) {
        WorkerProfileEntity entity = repository.findById(profile.id().toString())
                .orElseGet(WorkerProfileEntity::new);
        entity.id = profile.id().toString();
        entity.oidcSubject = profile.subject();
        entity.currency = profile.currency();
        entity.timeZone = profile.timeZone().getId();
        return toDomain(repository.save(entity));
    }

    private static WorkerProfile toDomain(WorkerProfileEntity entity) {
        return new WorkerProfile(UUID.fromString(entity.id), entity.oidcSubject, entity.currency,
                ZoneId.of(entity.timeZone));
    }
}
