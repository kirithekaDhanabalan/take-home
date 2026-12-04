package com.takehome.domain;

import java.time.ZoneId;
import java.util.UUID;

public record WorkerProfile(UUID id, String subject, String currency, ZoneId timeZone) {
    public WorkerProfile {
        if (id == null || subject == null || subject.isBlank() || currency == null || timeZone == null) {
            throw new IllegalArgumentException("Worker profile values are required");
        }
    }
}
