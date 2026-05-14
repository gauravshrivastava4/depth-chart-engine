package com.fanduel.challenge.utils.dataloader;

import com.fanduel.challenge.depthchart.repository.InMemoryDepthChartRepository;
import com.fanduel.challenge.depthchart.service.DefaultDepthChartService;
import com.fanduel.challenge.depthchart.service.DepthChartService;
import com.fanduel.challenge.position.repository.InMemoryPositionRepository;
import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.repository.InMemoryTeamRepository;
import com.fanduel.challenge.team.service.TeamService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigDataLoaderCoordinatorTest {

    private SportService sportService;
    private TeamService teamService;
    private PositionService positionService;
    private DepthChartService depthChartService;
    private ObjectMapper objectMapper;

    private SportDataLoader sportDataLoader;
    private TeamDataLoader teamDataLoader;
    private PositionDataLoader positionDataLoader;
    private DepthChartDataLoader depthChartDataLoader;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        sportService = new SportService(new InMemorySportRepository());
        teamService = new TeamService(new InMemoryTeamRepository(), sportService);
        positionService = new PositionService(new InMemoryPositionRepository(), sportService);
        depthChartService = new DefaultDepthChartService(
                new InMemoryDepthChartRepository(), teamService, positionService);

        sportDataLoader = new SportDataLoader(sportService, objectMapper);
        teamDataLoader = new TeamDataLoader(teamService, objectMapper);
        positionDataLoader = new PositionDataLoader(positionService, objectMapper);
        depthChartDataLoader = new DepthChartDataLoader(depthChartService, objectMapper);
    }

    @Test
    @DisplayName("coordinator: disabled flag loads nothing")
    void coordinator_disabledLoadsNothing() {
        DataLoaderProperties disabledProps = new DataLoaderProperties(false);
        ConfigDataLoaderCoordinator coordinator = new ConfigDataLoaderCoordinator(
                disabledProps, sportDataLoader, teamDataLoader, positionDataLoader, depthChartDataLoader);

        assertDoesNotThrow(() -> coordinator.run());

        assertTrue(sportService.findByCode("NFL").isEmpty());
    }

    @Test
    @DisplayName("coordinator: enabled flag loads all config data")
    void coordinator_enabledLoadsAll() {
        DataLoaderProperties enabledProps = new DataLoaderProperties(true);
        ConfigDataLoaderCoordinator coordinator = new ConfigDataLoaderCoordinator(
                enabledProps, sportDataLoader, teamDataLoader, positionDataLoader, depthChartDataLoader);

        assertDoesNotThrow(() -> coordinator.run());

        assertTrue(sportService.findByCode("NFL").isPresent());
        assertTrue(teamService.findByCode("TB").isPresent());
        assertTrue(positionService.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("sportLoader: loads sports from JSON")
    void sportLoader_loadsSportsFromJson() {
        int loaded = sportDataLoader.load("config/test-sports.json");

        assertEquals(2, loaded);
        assertTrue(sportService.findByCode("NFL").isPresent());
        assertTrue(sportService.findByCode("NBA").isPresent());
    }

    @Test
    @DisplayName("sportLoader: empty array loads nothing")
    void sportLoader_emptyArrayLoadsNothing() {
        int loaded = sportDataLoader.load("config/empty-array.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("sportLoader: missing file returns zero")
    void sportLoader_missingFileReturnsZero() {
        int loaded = sportDataLoader.load("config/nonexistent.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("sportLoader: malformed JSON returns zero")
    void sportLoader_malformedJsonReturnsZero() {
        int loaded = sportDataLoader.load("config/malformed.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("sportLoader: duplicates are skipped gracefully")
    void sportLoader_duplicatesSkipped() {
        sportDataLoader.load("config/test-sports.json");
        int loaded = sportDataLoader.load("config/test-sports.json");

        assertEquals(0, loaded);
        assertTrue(sportService.findByCode("NFL").isPresent());
    }

    @Test
    @DisplayName("teamLoader: loads teams from JSON")
    void teamLoader_loadsTeamsFromJson() {
        sportDataLoader.load("config/test-sports.json");
        int loaded = teamDataLoader.load("config/test-teams.json");

        assertEquals(2, loaded);
        assertTrue(teamService.findByCode("TB").isPresent());
        assertTrue(teamService.findByCode("KC").isPresent());
    }

    @Test
    @DisplayName("teamLoader: empty array loads nothing")
    void teamLoader_emptyArrayLoadsNothing() {
        int loaded = teamDataLoader.load("config/empty-array.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("teamLoader: missing file returns zero")
    void teamLoader_missingFileReturnsZero() {
        int loaded = teamDataLoader.load("config/nonexistent.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("teamLoader: malformed JSON returns zero")
    void teamLoader_malformedJsonReturnsZero() {
        int loaded = teamDataLoader.load("config/malformed.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("teamLoader: teams without sport are skipped")
    void teamLoader_teamsWithoutSportSkipped() {
        int loaded = teamDataLoader.load("config/test-teams.json");

        assertEquals(0, loaded);
        assertTrue(teamService.findByCode("TB").isEmpty());
    }

    @Test
    @DisplayName("teamLoader: duplicates are skipped gracefully")
    void teamLoader_duplicatesSkipped() {
        sportDataLoader.load("config/test-sports.json");
        teamDataLoader.load("config/test-teams.json");
        int loaded = teamDataLoader.load("config/test-teams.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("positionLoader: loads positions from JSON")
    void positionLoader_loadsPositionsFromJson() {
        sportDataLoader.load("config/test-sports.json");
        int loaded = positionDataLoader.load("config/test-positions.json");

        assertEquals(3, loaded);
        assertTrue(positionService.exists("QB", "NFL"));
        assertTrue(positionService.exists("RB", "NFL"));
        assertTrue(positionService.exists("LWR", "NFL"));
    }

    @Test
    @DisplayName("positionLoader: empty array loads nothing")
    void positionLoader_emptyArrayLoadsNothing() {
        int loaded = positionDataLoader.load("config/empty-array.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("positionLoader: missing file returns zero")
    void positionLoader_missingFileReturnsZero() {
        int loaded = positionDataLoader.load("config/nonexistent.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("positionLoader: positions without sport are skipped")
    void positionLoader_positionsWithoutSportSkipped() {
        int loaded = positionDataLoader.load("config/test-positions.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("positionLoader: duplicates are skipped gracefully")
    void positionLoader_duplicatesSkipped() {
        sportDataLoader.load("config/test-sports.json");
        positionDataLoader.load("config/test-positions.json");
        int loaded = positionDataLoader.load("config/test-positions.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("depthChartLoader: loads depth chart entries from JSON")
    void depthChartLoader_loadsEntriesFromJson() {
        sportDataLoader.load("config/test-sports.json");
        teamDataLoader.load("config/test-teams.json");
        positionDataLoader.load("config/test-positions.json");

        int loaded = depthChartDataLoader.load("config/test-depth-charts.json");

        assertEquals(3, loaded);
        assertEquals(2, depthChartService.getFullDepthChart("TB").positions().get("QB").size());
        assertEquals(1, depthChartService.getFullDepthChart("TB").positions().get("LWR").size());
    }

    @Test
    @DisplayName("depthChartLoader: empty array loads nothing")
    void depthChartLoader_emptyArrayLoadsNothing() {
        int loaded = depthChartDataLoader.load("config/empty-array.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("depthChartLoader: missing file returns zero")
    void depthChartLoader_missingFileReturnsZero() {
        int loaded = depthChartDataLoader.load("config/nonexistent.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("depthChartLoader: entries without team/position are skipped")
    void depthChartLoader_entriesWithoutPrerequisitesSkipped() {
        int loaded = depthChartDataLoader.load("config/test-depth-charts.json");

        assertEquals(0, loaded);
    }

    @Test
    @DisplayName("partial: sports only — no teams or positions loaded")
    void partial_sportsOnlyNoTeamsOrPositions() {
        sportDataLoader.load("config/test-sports.json");

        assertTrue(sportService.findByCode("NFL").isPresent());
        assertTrue(teamService.findByCode("TB").isEmpty());
        assertFalse(positionService.exists("QB", "NFL"));
    }

    @Test
    @DisplayName("partial: sports and teams — no positions loaded")
    void partial_sportsAndTeamsNoPositions() {
        sportDataLoader.load("config/test-sports.json");
        teamDataLoader.load("config/test-teams.json");

        assertTrue(teamService.findByCode("TB").isPresent());
        assertFalse(positionService.exists("QB", "NFL"));
    }
}
