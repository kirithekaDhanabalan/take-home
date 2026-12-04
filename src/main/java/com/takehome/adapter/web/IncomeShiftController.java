package com.takehome.adapter.web;

import com.takehome.application.IncomeShiftService;
import com.takehome.application.WorkerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shifts")
public class IncomeShiftController {
    private final IncomeShiftService shifts;
    private final WorkerProfileService profiles;

    public IncomeShiftController(IncomeShiftService shifts, WorkerProfileService profiles) {
        this.shifts = shifts;
        this.profiles = profiles;
    }

    @PostMapping
    ResponseEntity<IncomeShiftResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody IncomeShiftRequest request) {
        var created = shifts.create(jwt.getSubject(), request.toValues());
        String currency = profiles.get(jwt.getSubject()).currency();
        return ResponseEntity.created(URI.create("/api/v1/shifts/" + created.id()))
                .body(IncomeShiftResponse.from(created, currency));
    }

    @GetMapping
    List<IncomeShiftResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        String currency = profiles.get(jwt.getSubject()).currency();
        return shifts.list(jwt.getSubject(), from, to).stream()
                .map(shift -> IncomeShiftResponse.from(shift, currency)).toList();
    }

    @GetMapping("/{id}")
    IncomeShiftResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        String subject = jwt.getSubject();
        return IncomeShiftResponse.from(shifts.get(subject, id), profiles.get(subject).currency());
    }

    @PutMapping("/{id}")
    IncomeShiftResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody IncomeShiftRequest request) {
        String subject = jwt.getSubject();
        return IncomeShiftResponse.from(shifts.update(subject, id, request.toValues()), profiles.get(subject).currency());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        shifts.delete(jwt.getSubject(), id);
        return ResponseEntity.noContent().build();
    }
}
