package com.fanduel.challenge.team.repository;

import com.fanduel.challenge.sport.model.Sport;
import com.fanduel.challenge.team.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTeamRepositoryTest {

    private InMemoryTeamRepository repository;
    private Sport nfl;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTeamRepository();
        nfl = new Sport("NFL", "National Football League");
    }

    @Test
    @DisplayName("save: should store a team")
    void save_shouldStoreTeam() {
        repository.save(new Team("TB", "Buccaneers", nfl));

        assertTrue(repository.findByCode("TB").isPresent());
    }

    @Test
    @DisplayName("save: should overwrite existing team with same code")
    void save_shouldOverwriteExisting() {
        repository.save(new Team("TB", "Buccaneers", nfl));
        repository.save(new Team("TB", "Tampa Bay Buccaneers", nfl));

        Optional<Team> found = repository.findByCode("TB");
        assertTrue(found.isPresent());
        assertEquals("Tampa Bay Buccaneers", found.get().name());
    }

    @Test
    @DisplayName("save: should store multiple teams independently")
    void save_shouldStoreMultiple() {
        repository.save(new Team("TB", "Buccaneers", nfl));
        repository.save(new Team("KC", "Chiefs", nfl));

        assertTrue(repository.findByCode("TB").isPresent());
        assertTrue(repository.findByCode("KC").isPresent());
    }

    @Test
    @DisplayName("findByCode: should return empty for non-existent code")
    void findByCode_shouldReturnEmptyForNonExistent() {
        assertTrue(repository.findByCode("INVALID").isEmpty());
    }

    @Test
    @DisplayName("findByCode: should return team when exists")
    void findByCode_shouldReturnWhenExists() {
        repository.save(new Team("TB", "Buccaneers", nfl));

        Optional<Team> found = repository.findByCode("TB");
        assertTrue(found.isPresent());
        assertEquals("TB", found.get().code());
        assertEquals("Buccaneers", found.get().name());
        assertEquals(nfl, found.get().sport());
    }

    @Test
    @DisplayName("findByCode: should be case-sensitive")
    void findByCode_shouldBeCaseSensitive() {
        repository.save(new Team("TB", "Buccaneers", nfl));

        assertTrue(repository.findByCode("TB").isPresent());
        assertTrue(repository.findByCode("tb").isEmpty());
        assertTrue(repository.findByCode("Tb").isEmpty());
    }
}
