package com.fanduel.challenge.position.repository;

import com.fanduel.challenge.position.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPositionRepositoryTest {

    private InMemoryPositionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPositionRepository();
    }

    @Test
    @DisplayName("save: should store a position")
    void save_shouldStorePosition() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));

        assertTrue(repository.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("save: should overwrite existing position with same key")
    void save_shouldOverwriteExisting() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));
        repository.save(new Position("QB", "Signal Caller", "OFFENSE", "NFL", 5));

        List<Position> positions = repository.listBySportCode("NFL");
        assertEquals(1, positions.size());
        assertEquals("Signal Caller", positions.get(0).name());
        assertEquals(5, positions.get(0).displayOrder());
    }

    @Test
    @DisplayName("save: same code for different sports stored separately")
    void save_sameCodeDifferentSports() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "CFL", 1));

        assertTrue(repository.exists("QB", "NFL"));
        assertTrue(repository.exists("QB", "CFL"));
        assertEquals(1, repository.listBySportCode("NFL").size());
        assertEquals(1, repository.listBySportCode("CFL").size());
    }

    @Test
    @DisplayName("exists: should return false for non-existent position")
    void exists_shouldReturnFalseForNonExistent() {
        assertFalse(repository.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("exists: should return false for wrong sport code")
    void exists_shouldReturnFalseForWrongSport() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));

        assertFalse(repository.exists("QB", "CFL"));
    }

    @Test
    @DisplayName("exists: should be case-sensitive")
    void exists_shouldBeCaseSensitive() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));

        assertTrue(repository.exists("QB", "NFL"));
        assertFalse(repository.exists("qb", "NFL"));
        assertFalse(repository.exists("QB", "nfl"));
    }

    @Test
    @DisplayName("listBySportCode: should return empty list for no positions")
    void listBySportCode_shouldReturnEmptyForNoPositions() {
        assertTrue(repository.listBySportCode("NFL").isEmpty());
    }

    @Test
    @DisplayName("listBySportCode: should return only positions for specified sport")
    void listBySportCode_shouldReturnForSportOnly() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));
        repository.save(new Position("RB", "Running Back", "OFFENSE", "NFL", 2));
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "CFL", 1));

        List<Position> nflPositions = repository.listBySportCode("NFL");

        assertEquals(2, nflPositions.size());
        assertTrue(nflPositions.stream().allMatch(p -> p.sportCode().equals("NFL")));
    }

    @Test
    @DisplayName("listBySportCode: should return positions ordered by display order")
    void listBySportCode_shouldReturnOrderedByDisplayOrder() {
        repository.save(new Position("LDE", "Left Defensive End", "DEFENSE", "NFL", 10));
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));
        repository.save(new Position("RB", "Running Back", "OFFENSE", "NFL", 5));

        List<Position> positions = repository.listBySportCode("NFL");

        assertEquals(3, positions.size());
        assertEquals("QB", positions.get(0).code());
        assertEquals("RB", positions.get(1).code());
        assertEquals("LDE", positions.get(2).code());
    }

    @Test
    @DisplayName("listBySportCode: should store multiple positions")
    void listBySportCode_shouldStoreMultiple() {
        repository.save(new Position("QB", "Quarterback", "OFFENSE", "NFL", 1));
        repository.save(new Position("RB", "Running Back", "OFFENSE", "NFL", 2));
        repository.save(new Position("LWR", "Left Wide Receiver", "OFFENSE", "NFL", 3));
        repository.save(new Position("LDE", "Left Defensive End", "DEFENSE", "NFL", 10));

        assertEquals(4, repository.listBySportCode("NFL").size());
    }
}
