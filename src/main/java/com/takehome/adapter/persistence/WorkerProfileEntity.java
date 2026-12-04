package com.takehome.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "worker_profile")
class WorkerProfileEntity {
    @Id
    @Column(length = 36, nullable = false)
    String id;

    @Column(name = "oidc_subject", nullable = false, unique = true, length = 128)
    String oidcSubject;

    @Column(nullable = false, length = 3)
    String currency;

    @Column(name = "time_zone", nullable = false, length = 64)
    String timeZone;

    protected WorkerProfileEntity() {
    }

    WorkerProfileEntity(String id, String oidcSubject, String currency, String timeZone) {
        this.id = id;
        this.oidcSubject = oidcSubject;
        this.currency = currency;
        this.timeZone = timeZone;
    }
}
