package com.takehome.adapter.persistence;

import com.takehome.domain.IncomeShift;
import com.takehome.domain.WorkerProfile;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
@Import({JpaWorkerProfileRepository.class, JpaIncomeShiftRepository.class})
class MySqlPersistenceTest {
    @Container
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4");

    @Autowired
    JpaWorkerProfileRepository profiles;

    @Autowired
    JpaIncomeShiftRepository shifts;

    @Autowired
    Flyway flyway;

    @Test
    void migratesAndScopesShiftReadsToTheWorker() {
        assertEquals(2, flyway.info().applied().length);
        WorkerProfile first = profiles.save(new WorkerProfile(UUID.randomUUID(), "worker-a", "USD", ZoneId.of("UTC")));
        WorkerProfile second = profiles.save(new WorkerProfile(UUID.randomUUID(), "worker-b", "EUR", ZoneId.of("Europe/Paris")));
        IncomeShift shift = new IncomeShift(UUID.randomUUID(), first.id(), LocalDate.of(2026, 7, 8),
                java.time.LocalTime.of(9, 0), java.time.LocalTime.of(11, 30), new BigDecimal("2.5"), new BigDecimal("12.3"), "Example Platform",
                new BigDecimal("40.00"), new BigDecimal("5.00"), new BigDecimal("2.00"));
        shifts.save(shift);

        assertTrue(shifts.findByIdAndWorker(shift.id(), first.id()).isPresent());
        assertFalse(shifts.findByIdAndWorker(shift.id(), second.id()).isPresent());
        assertEquals(1, shifts.findByWorkerAndDateRange(first.id(), shift.workDate(), shift.workDate()).size());
        assertEquals(java.time.LocalTime.of(9, 0), shifts.findByIdAndWorker(shift.id(), first.id()).orElseThrow().startTime());
        assertTrue(shifts.findByWorkerAndDateRange(second.id(), shift.workDate(), shift.workDate()).isEmpty());
    }
}
