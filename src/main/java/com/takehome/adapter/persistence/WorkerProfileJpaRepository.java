package com.takehome.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface WorkerProfileJpaRepository extends JpaRepository<WorkerProfileEntity, String> {
    Optional<WorkerProfileEntity> findByOidcSubject(String oidcSubject);
}
