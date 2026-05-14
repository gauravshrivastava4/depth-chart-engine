package com.fanduel.challenge.sport.service;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.model.Sport;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SportServiceTest {

    private SportService service;

    @BeforeEach
    void setUp() {
        service = new SportService(new InMemorySportRepository());
    }

    @Test
    @DisplayName("createSport: should create and return sport")
    void createSport_shouldCreateAndReturn() {
        Sport sport = service.createSport("NFL", "National Football League");

        assertEquals("NFL", sport.code());
        assertEquals("National Football League", sport.name());
    }

    @Test
    @DisplayName("createSport: should throw on duplicate code")
    void createSport_shouldThrowOnDuplicate() {
        service.createSport("NFL", "National Football League");

        assertThrows(DuplicateResourceException.class,
                () -> service.createSport("NFL", "NFL Football"));
    }

    @Test
    @DisplayName("createSport: should allow multiple sports")
    void createSport_shouldAllowMultiple() {
        service.createSport("NFL", "National Football League");
        service.createSport("NBA", "National Basketball Association");
        service.createSport("MLB", "Major League Baseball");

        assertTrue(service.findByCode("NFL").isPresent());
        assertTrue(service.findByCode("NBA").isPresent());
        assertTrue(service.findByCode("MLB").isPresent());
    }

    @Test
    @DisplayName("findByCode: should return empty for non-existent sport")
    void findByCode_shouldReturnEmptyForNonExistent() {
        Optional<Sport> found = service.findByCode("INVALID");
        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("findByCode: should return sport when exists")
    void findByCode_shouldReturnSportWhenExists() {
        service.createSport("NFL", "National Football League");

        Optional<Sport> found = service.findByCode("NFL");
        assertTrue(found.isPresent());
        assertEquals("NFL", found.get().code());
        assertEquals("National Football League", found.get().name());
    }

    @Test
    @DisplayName("findByCode: should be case-sensitive")
    void findByCode_shouldBeCaseSensitive() {
        service.createSport("NFL", "National Football League");

        assertTrue(service.findByCode("NFL").isPresent());
        assertTrue(service.findByCode("nfl").isEmpty());
        assertTrue(service.findByCode("Nfl").isEmpty());
    }

    @Test
    @DisplayName("validation: rejects blank sport code")
    void validation_rejectsBlankSportCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSport("", "National Football League"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSport("   ", "National Football League"));
    }

    @Test
    @DisplayName("validation: rejects blank sport name")
    void validation_rejectsBlankSportName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSport("NFL", ""));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSport("NFL", "   "));
    }
}
