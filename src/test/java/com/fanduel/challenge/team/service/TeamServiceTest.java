package com.fanduel.challenge.team.service;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.exception.SportNotFoundException;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.model.Team;
import com.fanduel.challenge.team.repository.InMemoryTeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TeamServiceTest {

    private TeamService service;
    private SportService sportService;

    @BeforeEach
    void setUp() {
        sportService = new SportService(new InMemorySportRepository());
        service = new TeamService(new InMemoryTeamRepository(), sportService);
        sportService.createSport("NFL", "National Football League");
    }

    @Test
    @DisplayName("createTeam: should create team linked to sport")
    void createTeam_shouldCreateLinkedToSport() {
        Team team = service.createTeam("NFL", "TB", "Buccaneers");

        assertEquals("TB", team.code());
        assertEquals("Buccaneers", team.name());
        assertEquals("NFL", team.sport().code());
    }

    @Test
    @DisplayName("createTeam: should throw on duplicate team code")
    void createTeam_shouldThrowOnDuplicate() {
        service.createTeam("NFL", "TB", "Buccaneers");

        assertThrows(DuplicateResourceException.class,
                () -> service.createTeam("NFL", "TB", "Tampa Bay Buccaneers"));
    }

    @Test
    @DisplayName("createTeam: should throw when sport not found")
    void createTeam_shouldThrowWhenSportNotFound() {
        assertThrows(SportNotFoundException.class,
                () -> service.createTeam("INVALID", "TB", "Buccaneers"));
    }

    @Test
    @DisplayName("createTeam: should allow multiple teams")
    void createTeam_shouldAllowMultiple() {
        service.createTeam("NFL", "TB", "Buccaneers");
        service.createTeam("NFL", "KC", "Chiefs");

        assertTrue(service.findByCode("TB").isPresent());
        assertTrue(service.findByCode("KC").isPresent());
    }

    @Test
    @DisplayName("findByCode: should return empty for non-existent team")
    void findByCode_shouldReturnEmptyForNonExistent() {
        Optional<Team> found = service.findByCode("INVALID");
        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("findByCode: should return team when exists")
    void findByCode_shouldReturnTeamWhenExists() {
        service.createTeam("NFL", "TB", "Buccaneers");

        Optional<Team> found = service.findByCode("TB");
        assertTrue(found.isPresent());
        assertEquals("TB", found.get().code());
        assertEquals("Buccaneers", found.get().name());
        assertEquals("NFL", found.get().sport().code());
    }

    @Test
    @DisplayName("findByCode: should be case-sensitive")
    void findByCode_shouldBeCaseSensitive() {
        service.createTeam("NFL", "TB", "Buccaneers");

        assertTrue(service.findByCode("TB").isPresent());
        assertTrue(service.findByCode("tb").isEmpty());
        assertTrue(service.findByCode("Tb").isEmpty());
    }

    @Test
    @DisplayName("validation: rejects blank team code")
    void validation_rejectsBlankTeamCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createTeam("NFL", "", "Buccaneers"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createTeam("NFL", "   ", "Buccaneers"));
    }

    @Test
    @DisplayName("validation: rejects blank team name")
    void validation_rejectsBlankTeamName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createTeam("NFL", "TB", ""));
    }
}
