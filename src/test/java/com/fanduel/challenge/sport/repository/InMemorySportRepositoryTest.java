package com.fanduel.challenge.sport.repository;

import com.fanduel.challenge.sport.model.Sport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemorySportRepositoryTest {

    private InMemorySportRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemorySportRepository();
    }

    @Test
    @DisplayName("save: should store a sport")
    void save_shouldStoreSport() {
        repository.save(new Sport("NFL", "National Football League"));

        assertTrue(repository.findByCode("NFL").isPresent());
    }

    @Test
    @DisplayName("save: should overwrite existing sport with same code")
    void save_shouldOverwriteExisting() {
        repository.save(new Sport("NFL", "National Football League"));
        repository.save(new Sport("NFL", "Updated Name"));

        Optional<Sport> found = repository.findByCode("NFL");
        assertTrue(found.isPresent());
        assertEquals("Updated Name", found.get().name());
    }

    @Test
    @DisplayName("save: should store multiple sports independently")
    void save_shouldStoreMultiple() {
        repository.save(new Sport("NFL", "National Football League"));
        repository.save(new Sport("NBA", "National Basketball Association"));

        assertTrue(repository.findByCode("NFL").isPresent());
        assertTrue(repository.findByCode("NBA").isPresent());
    }

    @Test
    @DisplayName("findByCode: should return empty for non-existent code")
    void findByCode_shouldReturnEmptyForNonExistent() {
        assertTrue(repository.findByCode("INVALID").isEmpty());
    }

    @Test
    @DisplayName("findByCode: should return sport when exists")
    void findByCode_shouldReturnWhenExists() {
        repository.save(new Sport("NFL", "National Football League"));

        Optional<Sport> found = repository.findByCode("NFL");
        assertTrue(found.isPresent());
        assertEquals("NFL", found.get().code());
        assertEquals("National Football League", found.get().name());
    }

    @Test
    @DisplayName("findByCode: should be case-sensitive")
    void findByCode_shouldBeCaseSensitive() {
        repository.save(new Sport("NFL", "National Football League"));

        assertTrue(repository.findByCode("NFL").isPresent());
        assertTrue(repository.findByCode("nfl").isEmpty());
        assertTrue(repository.findByCode("Nfl").isEmpty());
    }
}
