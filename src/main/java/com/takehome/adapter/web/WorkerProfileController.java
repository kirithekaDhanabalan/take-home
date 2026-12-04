package com.takehome.adapter.web;

import com.takehome.application.WorkerProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me/profile")
public class WorkerProfileController {
    private final WorkerProfileService profiles;

    public WorkerProfileController(WorkerProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    WorkerProfileResponse get(@AuthenticationPrincipal Jwt jwt) {
        return WorkerProfileResponse.from(profiles.get(jwt.getSubject()));
    }

    @PutMapping
    WorkerProfileResponse save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody WorkerProfileRequest request) {
        return WorkerProfileResponse.from(profiles.save(jwt.getSubject(), request.currency(), request.timeZone()));
    }
}
