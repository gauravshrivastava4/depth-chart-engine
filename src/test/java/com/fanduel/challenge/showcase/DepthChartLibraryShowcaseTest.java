package com.fanduel.challenge.showcase;

import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.depthchart.repository.InMemoryDepthChartRepository;
import com.fanduel.challenge.depthchart.service.DefaultDepthChartService;
import com.fanduel.challenge.depthchart.service.DepthChartService;
import com.fanduel.challenge.player.model.Player;
import com.fanduel.challenge.position.repository.InMemoryPositionRepository;
import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.repository.InMemoryTeamRepository;
import com.fanduel.challenge.team.service.TeamService;
import com.fanduel.challenge.utils.DepthChartFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Showcase test demonstrating the Depth Chart Library as a Java-to-Java integration.
 * Covers all challenge use cases using Tampa Bay Buccaneers data.
 */
class DepthChartLibraryShowcaseTest {

    private DepthChartService depthChartService;
    private static final String TEAM_CODE = "TB";

    // Sample players from the challenge specification
    private static final Player TOM_BRADY = new Player(12, "Tom Brady");
    private static final Player BLAINE_GABBERT = new Player(11, "Blaine Gabbert");
    private static final Player KYLE_TRASK = new Player(2, "Kyle Trask");
    private static final Player MIKE_EVANS = new Player(13, "Mike Evans");
    private static final Player JAELON_DARDEN = new Player(1, "Jaelon Darden");
    private static final Player SCOTT_MILLER = new Player(10, "Scott Miller");

    // Additional players for edge case demonstrations
    private static final Player JOSH_WELLS = new Player(72, "Josh Wells");
    private static final Player DONOVAN_SMITH = new Player(76, "Donovan Smith");
    private static final Player TRISTAN_WIRFS = new Player(78, "Tristan Wirfs");

    @BeforeEach
    void setUpLibrary() {
        SportService sportService = new SportService(new InMemorySportRepository());
        TeamService teamService = new TeamService(new InMemoryTeamRepository(), sportService);
        PositionService positionService = new PositionService(new InMemoryPositionRepository(), sportService);

        sportService.createSport("NFL", "National Football League");
        teamService.createTeam("NFL", TEAM_CODE, "Buccaneers");

        positionService.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);
        positionService.createPosition("NFL", "LWR", "Left Wide Receiver", "OFFENSE", 2);
        positionService.createPosition("NFL", "RWR", "Right Wide Receiver", "OFFENSE", 3);
        positionService.createPosition("NFL", "SWR", "Slot Wide Receiver", "OFFENSE", 4);
        positionService.createPosition("NFL", "LT", "Left Tackle", "OFFENSE", 5);
        positionService.createPosition("NFL", "RT", "Right Tackle", "OFFENSE", 6);
        positionService.createPosition("NFL", "RB", "Running Back", "OFFENSE", 7);
        positionService.createPosition("NFL", "TE", "Tight End", "OFFENSE", 8);
        positionService.createPosition("NFL", "LDE", "Left Defensive End", "DEFENSE", 20);
        positionService.createPosition("NFL", "RDE", "Right Defensive End", "DEFENSE", 21);

        depthChartService = new DefaultDepthChartService(
                new InMemoryDepthChartRepository(), teamService, positionService);
    }

    @Test
    @DisplayName("addPlayer: add at specific depth position")
    void addPlayer_atSpecificDepth() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> qbDepth = chart.positions().get("QB");

        assertEquals(1, qbDepth.size());
        assertEquals(TOM_BRADY, qbDepth.get(0));
    }

    @Test
    @DisplayName("addPlayer: without depth appends to end")
    void addPlayer_withoutDepthAppendsToEnd() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, null);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> qbDepth = chart.positions().get("QB");

        assertEquals(2, qbDepth.size());
        assertEquals(TOM_BRADY, qbDepth.get(0));
        assertEquals(BLAINE_GABBERT, qbDepth.get(1));
    }

    @Test
    @DisplayName("addPlayer: shifts others down in depth")
    void addPlayer_shiftsOthersDown() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> qbDepth = chart.positions().get("QB");

        assertEquals(3, qbDepth.size());
        assertEquals(TOM_BRADY, qbDepth.get(0));
        assertEquals(BLAINE_GABBERT, qbDepth.get(1));
        assertEquals(KYLE_TRASK, qbDepth.get(2));
    }

    @Test
    @DisplayName("addPlayer: challenge example builds QB and LWR depth charts")
    void addPlayer_challengeExampleBuildsDepthCharts() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", JAELON_DARDEN, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", SCOTT_MILLER, 2);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);

        List<Player> qbDepth = chart.positions().get("QB");
        assertEquals(3, qbDepth.size());
        assertEquals(12, qbDepth.get(0).number());
        assertEquals(11, qbDepth.get(1).number());
        assertEquals(2, qbDepth.get(2).number());

        List<Player> lwrDepth = chart.positions().get("LWR");
        assertEquals(3, lwrDepth.size());
        assertEquals(13, lwrDepth.get(0).number());
        assertEquals(1, lwrDepth.get(1).number());
        assertEquals(10, lwrDepth.get(2).number());
    }

    @Test
    @DisplayName("removePlayer: returns the removed player")
    void removePlayer_returnsRemovedPlayer() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);

        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "LWR", MIKE_EVANS.number());

        assertTrue(removed.isPresent());
        assertEquals(13, removed.get().number());
        assertEquals("Mike Evans", removed.get().name());
    }

    @Test
    @DisplayName("removePlayer: promotes backups")
    void removePlayer_promotesBackups() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", JAELON_DARDEN, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", SCOTT_MILLER, 2);

        depthChartService.removePlayerFromDepthChart(TEAM_CODE, "LWR", MIKE_EVANS.number());

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> lwrDepth = chart.positions().get("LWR");

        assertEquals(2, lwrDepth.size());
        assertEquals(1, lwrDepth.get(0).number());
        assertEquals(10, lwrDepth.get(1).number());
    }

    @Test
    @DisplayName("removePlayer: not at position returns empty")
    void removePlayer_notAtPositionReturnsEmpty() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);

        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "QB", MIKE_EVANS.number());

        assertTrue(removed.isEmpty());
    }

    @Test
    @DisplayName("removePlayer: from empty position returns empty")
    void removePlayer_fromEmptyPositionReturnsEmpty() {
        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "RB", TOM_BRADY.number());

        assertTrue(removed.isEmpty());
    }

    @Test
    @DisplayName("getBackups: TomBrady returns BlaineGabbert and KyleTrask")
    void getBackups_tomBradyReturnsBackups() {
        setupChallengeDepthChart();

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());

        assertEquals(2, backups.size());
        assertEquals(11, backups.get(0).number());
        assertEquals(2, backups.get(1).number());
    }

    @Test
    @DisplayName("getBackups: JaelonDarden returns ScottMiller")
    void getBackups_jaelonDardenReturnsBackup() {
        setupChallengeDepthChart();

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "LWR", JAELON_DARDEN.number());

        assertEquals(1, backups.size());
        assertEquals(10, backups.get(0).number());
    }

    @Test
    @DisplayName("getBackups: MikeEvans at QB returns empty (player not at position)")
    void getBackups_mikeEvansAtQbReturnsEmpty() {
        setupChallengeDepthChart();

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", MIKE_EVANS.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getBackups: BlaineGabbert returns KyleTrask")
    void getBackups_blaineGabbertReturnsBackup() {
        setupChallengeDepthChart();

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());

        assertEquals(1, backups.size());
        assertEquals(2, backups.get(0).number());
    }

    @Test
    @DisplayName("getBackups: KyleTrask returns empty (last in depth)")
    void getBackups_kyleTraskReturnsEmpty() {
        setupChallengeDepthChart();

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", KYLE_TRASK.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getFullDepthChart: returns all positions with players")
    void getFullDepthChart_returnsAllPositions() {
        setupChallengeDepthChart();

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);

        assertEquals(TEAM_CODE, chart.team().code());
        assertEquals("Buccaneers", chart.team().name());
        assertTrue(chart.positions().containsKey("QB"));
        assertTrue(chart.positions().containsKey("LWR"));
        assertTrue(chart.positions().containsKey("RB"));

        String output = DepthChartFormatter.format(chart);
        assertTrue(output.contains("QB"));
        assertTrue(output.contains("(#12, Tom Brady)"));
    }

    @Test
    @DisplayName("getFullDepthChart: shows empty positions")
    void getFullDepthChart_showsEmptyPositions() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);

        assertFalse(chart.positions().get("QB").isEmpty());
        assertTrue(chart.positions().get("LWR").isEmpty());
        assertTrue(chart.positions().get("RB").isEmpty());
    }

    @Test
    @DisplayName("getFullDepthChart: challenge example full flow with remove")
    void getFullDepthChart_challengeExampleFullFlow() {
        setupChallengeDepthChart();

        DepthChart beforeChart = depthChartService.getFullDepthChart(TEAM_CODE);
        assertEquals(3, beforeChart.positions().get("QB").size());
        assertEquals(3, beforeChart.positions().get("LWR").size());

        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "LWR", MIKE_EVANS.number());
        assertTrue(removed.isPresent());
        assertEquals(13, removed.get().number());

        DepthChart afterChart = depthChartService.getFullDepthChart(TEAM_CODE);
        assertEquals(3, afterChart.positions().get("QB").size());
        assertEquals(2, afterChart.positions().get("LWR").size());

        List<Player> lwrAfter = afterChart.positions().get("LWR");
        assertEquals(1, lwrAfter.get(0).number());
        assertEquals(10, lwrAfter.get(1).number());
    }

    @Test
    @DisplayName("multiPosition: Josh Wells listed at both LT and RT")
    void multiPosition_joshWellsAtBothTackles() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", DONOVAN_SMITH, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", JOSH_WELLS, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", TRISTAN_WIRFS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", JOSH_WELLS, 1);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);

        assertEquals(72, chart.positions().get("LT").get(1).number());
        assertEquals(72, chart.positions().get("RT").get(1).number());
    }

    @Test
    @DisplayName("multiPosition: removing from one position keeps other")
    void multiPosition_removingFromOneKeepsOther() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", DONOVAN_SMITH, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", JOSH_WELLS, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", TRISTAN_WIRFS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", JOSH_WELLS, 1);

        depthChartService.removePlayerFromDepthChart(TEAM_CODE, "LT", JOSH_WELLS.number());

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);

        assertEquals(1, chart.positions().get("LT").size());
        assertEquals(76, chart.positions().get("LT").get(0).number());
        assertEquals(2, chart.positions().get("RT").size());
        assertEquals(72, chart.positions().get("RT").get(1).number());
    }

    @Test
    @DisplayName("multiPosition: getBackups works independently per position")
    void multiPosition_getBackupsWorksIndependently() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", DONOVAN_SMITH, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LT", JOSH_WELLS, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", JOSH_WELLS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "RT", TRISTAN_WIRFS, 1);

        List<Player> ltBackups = depthChartService.getBackups(TEAM_CODE, "LT", JOSH_WELLS.number());
        assertTrue(ltBackups.isEmpty());

        List<Player> rtBackups = depthChartService.getBackups(TEAM_CODE, "RT", JOSH_WELLS.number());
        assertEquals(1, rtBackups.size());
        assertEquals(78, rtBackups.get(0).number());
    }

    @Test
    @DisplayName("uniqueId: player number uniquely identifies player within team")
    void uniqueId_playerNumberIsUniqueIdentifier() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        Player tomBradyAgain = new Player(12, "Tom Brady");
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", tomBradyAgain, null);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        assertEquals(1, chart.positions().get("QB").size());
    }

    @Test
    @DisplayName("uniqueId: remove by player number")
    void uniqueId_removeByPlayerNumber() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "QB", 12);

        assertTrue(removed.isPresent());
        assertEquals(12, removed.get().number());
    }

    @Test
    @DisplayName("uniqueId: get backups by player number")
    void uniqueId_getBackupsByPlayerNumber() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", 12);

        assertEquals(1, backups.size());
        assertEquals(11, backups.get(0).number());
    }

    @Test
    @DisplayName("depthOrdering: insert at beginning shifts all down")
    void depthOrdering_insertAtBeginningShiftsAll() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 1);

        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        List<Player> backups = depthChartService.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(2, backups.size());
        assertEquals(11, backups.get(0).number());
        assertEquals(2, backups.get(1).number());
    }

    @Test
    @DisplayName("depthOrdering: insert in middle shifts only lower players")
    void depthOrdering_insertInMiddleShiftsLower() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 1);

        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> qbDepth = chart.positions().get("QB");

        assertEquals(12, qbDepth.get(0).number());
        assertEquals(11, qbDepth.get(1).number());
        assertEquals(2, qbDepth.get(2).number());
    }

    @Test
    @DisplayName("depthOrdering: depth beyond list size throws InvalidDepthException")
    void depthOrdering_beyondListSizeThrowsException() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        assertThrows(com.fanduel.challenge.depthchart.exception.InvalidDepthException.class, () ->
                depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 100));
    }

    @Test
    @DisplayName("depthOrdering: moving existing player to new depth")
    void depthOrdering_movingExistingPlayerToNewDepth() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, null);

        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        List<Player> qbDepth = chart.positions().get("QB");

        assertEquals(3, qbDepth.size());
        assertEquals(11, qbDepth.get(0).number());
        assertEquals(2, qbDepth.get(1).number());
        assertEquals(12, qbDepth.get(2).number());
    }

    @Test
    @DisplayName("pdfExample: complete challenge flow with exact formatted output")
    void pdfExample_completeFlowWithFormattedOutput() {
        // Setup per PDF: addPlayerToDepthChart calls
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", JAELON_DARDEN, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", SCOTT_MILLER, 2);

        // getBackups(QB, TomBrady) -> #11 – Blaine Gabbert, #2 – Kyle Trask
        List<Player> bradyBackups = depthChartService.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(2, bradyBackups.size());
        assertEquals("#11 – Blaine Gabbert", formatPlayer(bradyBackups.get(0)));
        assertEquals("#2 – Kyle Trask", formatPlayer(bradyBackups.get(1)));

        // getBackups(LWR, JaelonDarden) -> #10 – Scott Miller
        // Note: PDF shows "QB" but Jaelon Darden is only added to LWR — PDF typo
        List<Player> dardenBackups = depthChartService.getBackups(TEAM_CODE, "LWR", JAELON_DARDEN.number());
        assertEquals(1, dardenBackups.size());
        assertEquals("#10 – Scott Miller", formatPlayer(dardenBackups.get(0)));

        // getBackups(QB, MikeEvans) -> <NO LIST> (empty)
        List<Player> evansBackups = depthChartService.getBackups(TEAM_CODE, "QB", MIKE_EVANS.number());
        assertTrue(evansBackups.isEmpty());

        // getBackups(QB, BlaineGabbert) -> #2 – Kyle Trask
        List<Player> gabbertBackups = depthChartService.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());
        assertEquals(1, gabbertBackups.size());
        assertEquals("#2 – Kyle Trask", formatPlayer(gabbertBackups.get(0)));

        // getBackups(QB, KyleTrask) -> <NO LIST> (empty)
        List<Player> traskBackups = depthChartService.getBackups(TEAM_CODE, "QB", KYLE_TRASK.number());
        assertTrue(traskBackups.isEmpty());

        // getFullDepthChart() -> formatted output
        DepthChart chart = depthChartService.getFullDepthChart(TEAM_CODE);
        String formatted = DepthChartFormatter.format(chart);
        assertTrue(formatted.contains("QB – (#12, Tom Brady), (#11, Blaine Gabbert), (#2, Kyle Trask)"));
        assertTrue(formatted.contains("LWR – (#13, Mike Evans), (#1, Jaelon Darden), (#10, Scott Miller)"));

        // removePlayerFromDepthChart(LWR, MikeEvans) -> #13 – Mike Evans
        Optional<Player> removed = depthChartService.removePlayerFromDepthChart(TEAM_CODE, "LWR", MIKE_EVANS.number());
        assertTrue(removed.isPresent());
        assertEquals("#13 – Mike Evans", formatPlayer(removed.get()));

        // getFullDepthChart() after remove
        DepthChart afterChart = depthChartService.getFullDepthChart(TEAM_CODE);
        String afterFormatted = DepthChartFormatter.format(afterChart);
        assertTrue(afterFormatted.contains("QB – (#12, Tom Brady), (#11, Blaine Gabbert), (#2, Kyle Trask)"));
        assertTrue(afterFormatted.contains("LWR – (#1, Jaelon Darden), (#10, Scott Miller)"));
        assertFalse(afterFormatted.contains("Mike Evans"));
    }

    private String formatPlayer(final Player player) {
        return "#" + player.number() + " – " + player.name();
    }

    private void setupChallengeDepthChart() {
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", JAELON_DARDEN, 1);
        depthChartService.addPlayerToDepthChart(TEAM_CODE, "LWR", SCOTT_MILLER, 2);
    }

}
