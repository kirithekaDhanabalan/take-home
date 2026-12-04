package com.takehome.application.port;

import com.takehome.domain.WorkerProfile;

import java.util.Optional;
import java.util.UUID;

public interface WorkerProfileRepository {
    Optional<WorkerProfile> findBySubject(String subject);

    Optional<WorkerProfile> findById(UUID id);

    WorkerProfile save(WorkerProfile profile);
}
