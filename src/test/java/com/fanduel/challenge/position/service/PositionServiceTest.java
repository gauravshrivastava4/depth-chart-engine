package com.fanduel.challenge.position.service;

import com.fanduel.challenge.position.model.Position;
import com.fanduel.challenge.position.repository.InMemoryPositionRepository;
import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.exception.SportNotFoundException;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PositionServiceTest {

    private PositionService service;

    @BeforeEach
    void setUp() {
        SportService sportService = new SportService(new InMemorySportRepository());
        sportService.createSport("NFL", "National Football League");
        sportService.createSport("CFL", "Canadian Football League");

        service = new PositionService(new InMemoryPositionRepository(), sportService);
    }

    @Test
    @DisplayName("createPosition: should create position linked to sport")
    void createPosition_shouldCreate() {
        Position position = service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);

        assertEquals("QB", position.code());
        assertEquals("Quarterback", position.name());
        assertEquals("NFL", position.sportCode());
        assertTrue(service.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("createPosition: should throw on duplicate position for same sport")
    void createPosition_shouldThrowOnDuplicate() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);

        assertThrows(DuplicateResourceException.class,
                () -> service.createPosition("NFL", "QB", "Signal Caller", "OFFENSE", 5));
    }

    @Test
    @DisplayName("createPosition: should throw when sport not found")
    void createPosition_shouldThrowWhenSportNotFound() {
        assertThrows(SportNotFoundException.class,
                () -> service.createPosition("INVALID", "QB", "Quarterback", "OFFENSE", 1));
    }

    @Test
    @DisplayName("createPosition: should allow same code for different sports")
    void createPosition_shouldAllowSameCodeForDifferentSports() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);
        service.createPosition("CFL", "QB", "Quarterback", "OFFENSE", 1);

        assertTrue(service.exists("QB", "NFL"));
        assertTrue(service.exists("QB", "CFL"));
    }

    @Test
    @DisplayName("exists: should return false for non-existent position")
    void exists_shouldReturnFalseForNonExistent() {
        assertFalse(service.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("exists: should return false for wrong sport code")
    void exists_shouldReturnFalseForWrongSport() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);

        assertFalse(service.exists("QB", "CFL"));
    }

    @Test
    @DisplayName("exists: should return true when position exists")
    void exists_shouldReturnTrueWhenExists() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);

        assertTrue(service.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("exists: should be case-sensitive")
    void exists_shouldBeCaseSensitive() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);

        assertTrue(service.exists("QB", "NFL"));
        assertFalse(service.exists("qb", "NFL"));
        assertFalse(service.exists("QB", "nfl"));
    }

    @Test
    @DisplayName("listBySportCodeOrdered: should return empty list for no positions")
    void listBySportCodeOrdered_shouldReturnEmptyForNoPositions() {
        List<Position> positions = service.listBySportCodeOrdered("NFL");

        assertTrue(positions.isEmpty());
    }

    @Test
    @DisplayName("listBySportCodeOrdered: should return positions for sport only")
    void listBySportCodeOrdered_shouldReturnPositionsForSportOnly() {
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);
        service.createPosition("NFL", "RB", "Running Back", "OFFENSE", 2);
        service.createPosition("CFL", "QB", "Quarterback", "OFFENSE", 1);

        List<Position> nflPositions = service.listBySportCodeOrdered("NFL");

        assertEquals(2, nflPositions.size());
        assertTrue(nflPositions.stream().allMatch(p -> p.sportCode().equals("NFL")));
    }

    @Test
    @DisplayName("listBySportCodeOrdered: should return positions ordered by display order")
    void listBySportCodeOrdered_shouldReturnPositionsOrderedByDisplayOrder() {
        service.createPosition("NFL", "LDE", "Left Defensive End", "DEFENSE", 10);
        service.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);
        service.createPosition("NFL", "RB", "Running Back", "OFFENSE", 5);

        List<Position> positions = service.listBySportCodeOrdered("NFL");

        assertEquals(3, positions.size());
        assertEquals("QB", positions.get(0).code());
        assertEquals("RB", positions.get(1).code());
        assertEquals("LDE", positions.get(2).code());
    }

    @Test
    @DisplayName("validation: rejects blank position code")
    void validation_rejectsBlankCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createPosition("NFL", "", "Name", "OFFENSE", 1));
    }

    @Test
    @DisplayName("validation: rejects blank position name")
    void validation_rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createPosition("NFL", "QB", "", "OFFENSE", 1));
    }

    @Test
    @DisplayName("validation: rejects blank category")
    void validation_rejectsBlankCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createPosition("NFL", "QB", "Quarterback", "", 1));
    }
}
