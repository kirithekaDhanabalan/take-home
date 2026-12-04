package com.takehome.adapter.web;

import com.takehome.domain.WorkerProfile;

public record WorkerProfileResponse(String currency, String timeZone) {
    static WorkerProfileResponse from(WorkerProfile profile) {
        return new WorkerProfileResponse(profile.currency(), profile.timeZone().getId());
    }
}
