package com.fanduel.challenge.showcase;

import com.fanduel.challenge.utils.dataloader.DepthChartDataLoader;
import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.depthchart.repository.InMemoryDepthChartRepository;
import com.fanduel.challenge.depthchart.service.DefaultDepthChartService;
import com.fanduel.challenge.depthchart.service.DepthChartService;
import com.fanduel.challenge.utils.dataloader.PositionDataLoader;
import com.fanduel.challenge.utils.dataloader.SportDataLoader;
import com.fanduel.challenge.utils.dataloader.TeamDataLoader;
import com.fanduel.challenge.player.model.Player;
import com.fanduel.challenge.position.repository.InMemoryPositionRepository;
import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.repository.InMemoryTeamRepository;
import com.fanduel.challenge.team.service.TeamService;
import com.fanduel.challenge.utils.DepthChartFormatter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end showcase that loads depth chart data from config JSON files
 * and exercises all four challenge use cases through the public engine APIs.
 */
class JsonDepthChartShowcaseTest {

    private DepthChartService service;
    private static final String TEAM_CODE = "TB";

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        SportService sportService = new SportService(new InMemorySportRepository());
        TeamService teamService = new TeamService(new InMemoryTeamRepository(), sportService);
        PositionService positionService = new PositionService(new InMemoryPositionRepository(), sportService);
        service = new DefaultDepthChartService(
                new InMemoryDepthChartRepository(), teamService, positionService);

        new SportDataLoader(sportService, objectMapper).load("config/sports.json");
        new TeamDataLoader(teamService, objectMapper).load("config/teams.json");
        new PositionDataLoader(positionService, objectMapper).load("config/positions.json");
        new DepthChartDataLoader(service, objectMapper).load("config/depth-charts.json");
    }

    @Nested
    @DisplayName("addPlayerToDepthChart")
    class AddPlayer {

        @Test
        @DisplayName("JSON load populates depth chart — output matches expected file")
        void jsonLoad_outputMatchesExpectedFile() {
            String actual = DepthChartFormatter.format(service.getFullDepthChart(TEAM_CODE));
            String expected = readClasspathFile("expected-depth-chart-output.txt");
            assertEquals(expected, actual);
        }

        @Test
        @DisplayName("adding without depth appends to end")
        void addWithoutDepth_appendsToEnd() {
            service.addPlayerToDepthChart(TEAM_CODE, "QB", new Player(99, "New QB"));

            List<Player> qbs = service.getFullDepthChart(TEAM_CODE).positions().get("QB");
            assertEquals(4, qbs.size());
            assertEquals(new Player(99, "New QB"), qbs.get(3));
        }

        @Test
        @DisplayName("adding with depth shifts others down")
        void addWithDepth_shiftsOthersDown() {
            service.addPlayerToDepthChart(TEAM_CODE, "QB", new Player(99, "New QB"), 0);

            List<Player> qbs = service.getFullDepthChart(TEAM_CODE).positions().get("QB");
            assertEquals(4, qbs.size());
            assertEquals(new Player(99, "New QB"), qbs.get(0));
            assertEquals(new Player(12, "Tom Brady"), qbs.get(1));
        }

        @Test
        @DisplayName("adding existing player moves them (no duplicates)")
        void addExistingPlayer_movesToNewDepth() {
            service.addPlayerToDepthChart(TEAM_CODE, "QB", new Player(2, "Kyle Trask"), 0);

            List<Player> qbs = service.getFullDepthChart(TEAM_CODE).positions().get("QB");
            assertEquals(3, qbs.size());
            assertEquals(new Player(2, "Kyle Trask"), qbs.get(0));
            assertEquals(new Player(12, "Tom Brady"), qbs.get(1));
            assertEquals(new Player(11, "Blaine Gabbert"), qbs.get(2));
        }
    }

    @Nested
    @DisplayName("removePlayerFromDepthChart")
    class RemovePlayer {

        @Test
        @DisplayName("removes player and returns them")
        void remove_returnsRemovedPlayer() {
            Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", 12);

            assertTrue(removed.isPresent());
            assertEquals(new Player(12, "Tom Brady"), removed.get());
        }

        @Test
        @DisplayName("remaining players move up after removal")
        void remove_promotesRemainingPlayers() {
            service.removePlayerFromDepthChart(TEAM_CODE, "QB", 12);

            List<Player> qbs = service.getFullDepthChart(TEAM_CODE).positions().get("QB");
            assertEquals(2, qbs.size());
            assertEquals(new Player(11, "Blaine Gabbert"), qbs.get(0));
            assertEquals(new Player(2, "Kyle Trask"), qbs.get(1));
        }

        @Test
        @DisplayName("returns empty if player not at position")
        void remove_returnsEmptyIfNotFound() {
            Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", 999);

            assertTrue(removed.isEmpty());
        }
    }

    @Nested
    @DisplayName("getBackups")
    class GetBackups {

        @Test
        @DisplayName("returns all players below the given player")
        void getBackups_returnsPlayersBelow() {
            List<Player> backups = service.getBackups(TEAM_CODE, "QB", 12);

            assertEquals(2, backups.size());
            assertEquals(new Player(11, "Blaine Gabbert"), backups.get(0));
            assertEquals(new Player(2, "Kyle Trask"), backups.get(1));
        }

        @Test
        @DisplayName("returns empty if player is last in depth")
        void getBackups_emptyIfLast() {
            List<Player> backups = service.getBackups(TEAM_CODE, "QB", 2);

            assertTrue(backups.isEmpty());
        }

        @Test
        @DisplayName("returns empty if player not at position")
        void getBackups_emptyIfNotFound() {
            List<Player> backups = service.getBackups(TEAM_CODE, "QB", 999);

            assertTrue(backups.isEmpty());
        }
    }

    @Nested
    @DisplayName("getFullDepthChart")
    class GetFullDepthChart {

        @Test
        @DisplayName("includes all positions with players")
        void fullChart_includesAllPositions() {
            DepthChart chart = service.getFullDepthChart(TEAM_CODE);
            Map<String, List<Player>> positions = chart.positions();

            assertTrue(positions.containsKey("QB"));
            assertTrue(positions.containsKey("RB"));
            assertTrue(positions.containsKey("LWR"));
            assertTrue(positions.containsKey("LDE"));
            assertTrue(positions.containsKey("PK"));
            assertTrue(positions.containsKey("KR"));
        }

        @Test
        @DisplayName("player can appear at multiple positions")
        void fullChart_playerAtMultiplePositions() {
            DepthChart chart = service.getFullDepthChart(TEAM_CODE);

            Player joshWells = new Player(72, "Josh Wells");
            assertTrue(chart.positions().get("LT").contains(joshWells));
            assertTrue(chart.positions().get("RT").contains(joshWells));
        }

        @Test
        @DisplayName("formatted output matches expected file")
        void fullChart_formattedOutputMatchesFile() {
            String actual = DepthChartFormatter.format(service.getFullDepthChart(TEAM_CODE));
            String expected = readClasspathFile("expected-depth-chart-output.txt");
            assertEquals(expected, actual);
        }
    }

    private static String readClasspathFile(final String resourcePath) {
        try (InputStream is = JsonDepthChartShowcaseTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read: " + resourcePath, e);
        }
    }
}
