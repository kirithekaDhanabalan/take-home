package com.takehome.application;

import com.takehome.application.port.IncomeShiftRepository;
import com.takehome.application.port.WorkerProfileRepository;
import com.takehome.domain.WorkerProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Transactional
public class WorkerProfileService {
    private static final Pattern ISO_CODE = Pattern.compile("[A-Z]{3}");

    private final WorkerProfileRepository profiles;
    private final IncomeShiftRepository shifts;

    public WorkerProfileService(WorkerProfileRepository profiles, IncomeShiftRepository shifts) {
        this.profiles = profiles;
        this.shifts = shifts;
    }

    @Transactional(readOnly = true)
    public WorkerProfile get(String subject) {
        return profiles.findBySubject(subject).orElseThrow(WorkerProfileNotFoundException::new);
    }

    public WorkerProfile save(String subject, String currencyCode, String timeZoneId) {
        String normalizedCurrency = validateCurrency(currencyCode);
        ZoneId zoneId = validateTimeZone(timeZoneId);
        WorkerProfile current = profiles.findBySubject(subject).orElse(null);
        if (current == null) {
            return profiles.save(new WorkerProfile(UUID.randomUUID(), subject, normalizedCurrency, zoneId));
        }
        if (!current.currency().equals(normalizedCurrency) && shifts.existsForWorker(current.id())) {
            throw new CurrencyChangeNotAllowedException();
        }
        return profiles.save(new WorkerProfile(current.id(), subject, normalizedCurrency, zoneId));
    }

    private static String validateCurrency(String currencyCode) {
        if (currencyCode == null || !ISO_CODE.matcher(currencyCode).matches()) {
            throw new IllegalArgumentException("Currency must be a three-letter uppercase ISO code");
        }
        try {
            return Currency.getInstance(currencyCode).getCurrencyCode();
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Currency code is not recognized", exception);
        }
    }

    private static ZoneId validateTimeZone(String timeZoneId) {
        try {
            if (!ZoneId.getAvailableZoneIds().contains(timeZoneId)) {
                throw new IllegalArgumentException("Time zone must be a valid IANA time zone");
            }
            return ZoneId.of(timeZoneId);
        } catch (DateTimeException | NullPointerException exception) {
            throw new IllegalArgumentException("Time zone must be a valid IANA time zone", exception);
        }
    }
}
