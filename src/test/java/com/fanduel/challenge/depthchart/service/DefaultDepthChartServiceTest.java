package com.fanduel.challenge.depthchart.service;

import com.fanduel.challenge.depthchart.exception.InvalidDepthException;
import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.depthchart.repository.DepthChartRepository;
import com.fanduel.challenge.depthchart.repository.InMemoryDepthChartRepository;
import com.fanduel.challenge.player.model.Player;
import com.fanduel.challenge.position.exception.PositionNotFoundException;
import com.fanduel.challenge.position.model.Position;
import com.fanduel.challenge.position.repository.InMemoryPositionRepository;
import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.sport.model.Sport;
import com.fanduel.challenge.sport.repository.InMemorySportRepository;
import com.fanduel.challenge.sport.service.SportService;
import com.fanduel.challenge.team.exception.TeamNotFoundException;
import com.fanduel.challenge.team.model.Team;
import com.fanduel.challenge.team.repository.InMemoryTeamRepository;
import com.fanduel.challenge.team.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DefaultDepthChartService}.
 */
class DefaultDepthChartServiceTest {

    private DefaultDepthChartService service;
    private DepthChartRepository depthChartRepository;
    private TeamService teamService;
    private PositionService positionService;
    private SportService sportService;

    private static final String TEAM_CODE = "TB";
    private static final Player TOM_BRADY = new Player(12, "Tom Brady");
    private static final Player BLAINE_GABBERT = new Player(11, "Blaine Gabbert");
    private static final Player KYLE_TRASK = new Player(2, "Kyle Trask");
    private static final Player MIKE_EVANS = new Player(13, "Mike Evans");
    private static final Player JAELON_DARDEN = new Player(1, "Jaelon Darden");
    private static final Player SCOTT_MILLER = new Player(10, "Scott Miller");

    @BeforeEach
    void setUp() {
        depthChartRepository = new InMemoryDepthChartRepository();
        sportService = new SportService(new InMemorySportRepository());
        teamService = new TeamService(new InMemoryTeamRepository(), sportService);
        positionService = new PositionService(new InMemoryPositionRepository(), sportService);

        sportService.createSport("NFL", "National Football League");

        teamService.createTeam("NFL", TEAM_CODE, "Buccaneers");

        positionService.createPosition("NFL", "QB", "Quarterback", "OFFENSE", 1);
        positionService.createPosition("NFL", "LWR", "Left Wide Receiver", "OFFENSE", 2);
        positionService.createPosition("NFL", "RB", "Running Back", "OFFENSE", 3);
        positionService.createPosition("NFL", "LDE", "Left Defensive End", "DEFENSE", 10);

        service = new DefaultDepthChartService(depthChartRepository, teamService, positionService);
    }

    @Test
    @DisplayName("addPlayer: add to empty position list")
    void addPlayer_toEmptyPositionList() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        List<Player> qbPlayers = chart.positions().get("QB");

        assertEquals(1, qbPlayers.size());
        assertEquals(TOM_BRADY.number(), qbPlayers.get(0).number());
    }

    @Test
    @DisplayName("addPlayer: add at beginning shifts others down")
    void addPlayer_atBeginningShiftsOthersDown() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 1);

        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(2, backups.size());
        assertEquals(BLAINE_GABBERT.number(), backups.get(0).number());
        assertEquals(KYLE_TRASK.number(), backups.get(1).number());
    }

    @Test
    @DisplayName("addPlayer: add in middle shifts lower players down")
    void addPlayer_inMiddleShiftsLowerPlayersDown() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 1);

        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(2, backups.size());
        assertEquals(BLAINE_GABBERT.number(), backups.get(0).number());
        assertEquals(KYLE_TRASK.number(), backups.get(1).number());
    }

    @Test
    @DisplayName("addPlayer: add at end appends to list")
    void addPlayer_atEndAppendsToList() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);

        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());
        assertEquals(1, backups.size());
        assertEquals(KYLE_TRASK.number(), backups.get(0).number());
    }

    @Test
    @DisplayName("addPlayer: add beyond list size throws InvalidDepthException")
    void addPlayer_beyondListSizeThrowsException() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        InvalidDepthException exception = assertThrows(InvalidDepthException.class, () ->
                service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 100));

        assertTrue(exception.getMessage().contains("exceeds"));
    }

    @Test
    @DisplayName("addPlayer: add with null depth appends to end")
    void addPlayer_withNullDepthAppendsToEnd() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, null);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(1, backups.size());
    }

    @Test
    @DisplayName("addPlayer: add with null depth to empty position makes player starter")
    void addPlayer_withNullDepthToEmptyPositionMakesStarter() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, null);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        List<Player> qbPlayers = chart.positions().get("QB");

        assertEquals(1, qbPlayers.size());
        assertEquals(TOM_BRADY.number(), qbPlayers.get(0).number());
    }

    @Test
    @DisplayName("addPlayer: add duplicate player moves to new depth")
    void addPlayer_duplicateMovesToNewDepth() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, null);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());
        assertEquals(2, backups.size());
        assertEquals(KYLE_TRASK.number(), backups.get(0).number());
        assertEquals(TOM_BRADY.number(), backups.get(1).number());
    }

    @Test
    @DisplayName("addPlayer: add with negative depth throws InvalidDepthException")
    void addPlayer_withNegativeDepthThrowsException() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 0);

        InvalidDepthException exception = assertThrows(InvalidDepthException.class, () ->
                service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, -5));

        assertTrue(exception.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("addPlayer: throws exception for invalid team")
    void addPlayer_throwsExceptionForInvalidTeam() {
        assertThrows(TeamNotFoundException.class, () ->
                service.addPlayerToDepthChart("INVALID", "QB", TOM_BRADY, 0));
    }

    @Test
    @DisplayName("addPlayer: throws exception for invalid position")
    void addPlayer_throwsExceptionForInvalidPosition() {
        assertThrows(PositionNotFoundException.class, () ->
                service.addPlayerToDepthChart(TEAM_CODE, "INVALID", TOM_BRADY, 0));
    }

    @Test
    @DisplayName("removePlayer: remove existing player returns player")
    void removePlayer_existingReturnsPlayer() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", TOM_BRADY.number());

        assertTrue(removed.isPresent());
        assertEquals(TOM_BRADY.number(), removed.get().number());
    }

    @Test
    @DisplayName("removePlayer: remove starter promotes backups")
    void removePlayer_starterPromotesBackups() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        service.removePlayerFromDepthChart(TEAM_CODE, "QB", TOM_BRADY.number());

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        List<Player> qbPlayers = chart.positions().get("QB");
        assertEquals(2, qbPlayers.size());
        assertEquals(BLAINE_GABBERT.number(), qbPlayers.get(0).number());
    }

    @Test
    @DisplayName("removePlayer: remove middle player closes gap")
    void removePlayer_middleClosesGap() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        service.removePlayerFromDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT.number());

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(1, backups.size());
        assertEquals(KYLE_TRASK.number(), backups.get(0).number());
    }

    @Test
    @DisplayName("removePlayer: remove non-existent player returns empty")
    void removePlayer_nonExistentReturnsEmpty() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", MIKE_EVANS.number());

        assertTrue(removed.isEmpty());
    }

    @Test
    @DisplayName("removePlayer: remove from empty chart returns empty")
    void removePlayer_fromEmptyChartReturnsEmpty() {
        Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", TOM_BRADY.number());

        assertTrue(removed.isEmpty());
    }

    @Test
    @DisplayName("removePlayer: remove from wrong position returns empty")
    void removePlayer_fromWrongPositionReturnsEmpty() {
        service.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);

        Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "QB", MIKE_EVANS.number());

        assertTrue(removed.isEmpty());
    }

    @Test
    @DisplayName("getBackups: starter has all backups")
    void getBackups_starterHasAllBackups() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());

        assertEquals(2, backups.size());
        assertEquals(BLAINE_GABBERT.number(), backups.get(0).number());
        assertEquals(KYLE_TRASK.number(), backups.get(1).number());
    }

    @Test
    @DisplayName("getBackups: middle player has partial backups")
    void getBackups_middlePlayerHasPartialBackups() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());

        assertEquals(1, backups.size());
        assertEquals(KYLE_TRASK.number(), backups.get(0).number());
    }

    @Test
    @DisplayName("getBackups: last player has no backups")
    void getBackups_lastPlayerHasNoBackups() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", KYLE_TRASK.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getBackups: player not at position returns empty")
    void getBackups_playerNotAtPositionReturnsEmpty() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", MIKE_EVANS.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getBackups: empty chart returns empty")
    void getBackups_emptyChartReturnsEmpty() {
        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getBackups: single player has no backups")
    void getBackups_singlePlayerHasNoBackups() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        List<Player> backups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());

        assertTrue(backups.isEmpty());
    }

    @Test
    @DisplayName("getFullDepthChart: returns chart with multiple positions")
    void getFullDepthChart_returnsChartWithMultiplePositions() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "RB", new Player(28, "Leonard Fournette"), 0);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);

        assertEquals(TEAM_CODE, chart.team().code());
        assertEquals("Buccaneers", chart.team().name());
        assertEquals(1, chart.positions().get("QB").size());
        assertEquals(1, chart.positions().get("LWR").size());
        assertEquals(1, chart.positions().get("RB").size());
    }

    @Test
    @DisplayName("getFullDepthChart: returns chart with offense and defense positions")
    void getFullDepthChart_returnsChartWithOffenseAndDefensePositions() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "LDE", new Player(93, "Ndamukong Suh"), 0);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);

        assertTrue(chart.positions().containsKey("QB"));
        assertTrue(chart.positions().containsKey("LDE"));
    }

    @Test
    @DisplayName("getFullDepthChart: empty positions have empty player lists")
    void getFullDepthChart_emptyPositionsHaveEmptyPlayerLists() {
        DepthChart chart = service.getFullDepthChart(TEAM_CODE);

        assertTrue(chart.positions().get("QB").isEmpty());
    }

    @Test
    @DisplayName("getFullDepthChart: positions maintain insertion order")
    void getFullDepthChart_positionsMaintainInsertionOrder() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        List<Player> qbPlayers = chart.positions().get("QB");

        assertEquals(3, qbPlayers.size());
        assertEquals(TOM_BRADY.number(), qbPlayers.get(0).number());
        assertEquals(BLAINE_GABBERT.number(), qbPlayers.get(1).number());
        assertEquals(KYLE_TRASK.number(), qbPlayers.get(2).number());
    }

    @Test
    @DisplayName("multiPosition: same player can be on multiple positions")
    void multiPosition_samePlayerCanBeOnMultiplePositions() {
        Player joshWells = new Player(72, "Josh Wells");
        positionService.createPosition("NFL", "LT", "Left Tackle", "OFFENSE", 10);
        positionService.createPosition("NFL", "RT", "Right Tackle", "OFFENSE", 11);

        service.addPlayerToDepthChart(TEAM_CODE, "LT", joshWells, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "RT", joshWells, 0);

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);

        assertEquals(1, chart.positions().get("LT").stream().filter(p -> p.number().equals(72)).count());
        assertEquals(1, chart.positions().get("RT").stream().filter(p -> p.number().equals(72)).count());
    }

    @Test
    @DisplayName("multiPosition: removing from one position does not affect others")
    void multiPosition_removingFromOneDoesNotAffectOthers() {
        Player joshWells = new Player(72, "Josh Wells");
        positionService.createPosition("NFL", "LT", "Left Tackle", "OFFENSE", 10);
        positionService.createPosition("NFL", "RT", "Right Tackle", "OFFENSE", 11);

        service.addPlayerToDepthChart(TEAM_CODE, "LT", joshWells, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "RT", joshWells, 0);

        service.removePlayerFromDepthChart(TEAM_CODE, "LT", joshWells.number());

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        assertEquals(0, chart.positions().get("LT").size());
        assertEquals(1, chart.positions().get("RT").size());
    }

    @Test
    @DisplayName("teamIsolation: adding player to one team does not affect another")
    void teamIsolation_addingPlayerDoesNotAffectAnotherTeam() {
        teamService.createTeam("NFL", "KC", "Chiefs");

        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart("KC", "QB", new Player(15, "Patrick Mahomes"), 0);

        DepthChart tbChart = service.getFullDepthChart(TEAM_CODE);
        DepthChart kcChart = service.getFullDepthChart("KC");

        assertEquals(1, tbChart.positions().get("QB").size());
        assertEquals(TOM_BRADY.number(), tbChart.positions().get("QB").get(0).number());

        assertEquals(1, kcChart.positions().get("QB").size());
        assertEquals(15, kcChart.positions().get("QB").get(0).number());
    }

    @Test
    @DisplayName("teamIsolation: removing player from one team does not affect another")
    void teamIsolation_removingPlayerDoesNotAffectAnotherTeam() {
        teamService.createTeam("NFL", "KC", "Chiefs");

        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart("KC", "QB", new Player(15, "Patrick Mahomes"), 0);

        service.removePlayerFromDepthChart(TEAM_CODE, "QB", TOM_BRADY.number());

        DepthChart tbChart = service.getFullDepthChart(TEAM_CODE);
        DepthChart kcChart = service.getFullDepthChart("KC");

        assertTrue(tbChart.positions().get("QB").isEmpty());
        assertEquals(1, kcChart.positions().get("QB").size());
    }

    @Test
    @DisplayName("concurrency: concurrent adds produce no duplicates")
    void concurrency_concurrentAddsProduceNoDuplicates() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int playerNum = 100 + i;
            executor.submit(() -> {
                try {
                    Player player = new Player(playerNum, "Player " + playerNum);
                    service.addPlayerToDepthChart(TEAM_CODE, "QB", player, null);
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        assertEquals(threadCount, chart.positions().get("QB").size());
    }

    @Test
    @DisplayName("concurrency: concurrent removes do not corrupt list")
    void concurrency_concurrentRemovesDoNotCorruptList() throws InterruptedException {
        for (int i = 0; i < 20; i++) {
            service.addPlayerToDepthChart(TEAM_CODE, "QB", new Player(100 + i, "Player " + i), null);
        }

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger removedCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int playerNum = 100 + i;
            executor.submit(() -> {
                try {
                    if (service.removePlayerFromDepthChart(TEAM_CODE, "QB", playerNum).isPresent()) {
                        removedCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        assertEquals(20 - removedCount.get(), chart.positions().get("QB").size());
    }

    @Test
    @DisplayName("concurrency: concurrent reads during writes are safe")
    void concurrency_concurrentReadsDuringWritesAreSafe() throws InterruptedException {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);

        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger errors = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    if (idx % 2 == 0) {
                        Player player = new Player(100 + idx, "Player " + idx);
                        service.addPlayerToDepthChart(TEAM_CODE, "QB", player, null);
                    } else {
                        service.getFullDepthChart(TEAM_CODE);
                        service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
                    }
                } catch (Exception e) {
                    errors.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(0, errors.get(), "No errors during concurrent access");
    }

    @Test
    @DisplayName("challengeExample: complete PDF example flow")
    void challengeExample_completePdfFlow() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", TOM_BRADY, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", BLAINE_GABBERT, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "QB", KYLE_TRASK, 2);
        service.addPlayerToDepthChart(TEAM_CODE, "LWR", MIKE_EVANS, 0);
        service.addPlayerToDepthChart(TEAM_CODE, "LWR", JAELON_DARDEN, 1);
        service.addPlayerToDepthChart(TEAM_CODE, "LWR", SCOTT_MILLER, 2);

        // getBackups(QB, TomBrady) -> [BlaineGabbert, KyleTrask]
        List<Player> bradyBackups = service.getBackups(TEAM_CODE, "QB", TOM_BRADY.number());
        assertEquals(2, bradyBackups.size());
        assertEquals(11, bradyBackups.get(0).number());
        assertEquals(2, bradyBackups.get(1).number());

        // getBackups(LWR, JaelonDarden) -> [ScottMiller]
        List<Player> dardenBackups = service.getBackups(TEAM_CODE, "LWR", JAELON_DARDEN.number());
        assertEquals(1, dardenBackups.size());
        assertEquals(10, dardenBackups.get(0).number());

        // getBackups(QB, MikeEvans) -> [] (not at position)
        List<Player> evansBackups = service.getBackups(TEAM_CODE, "QB", MIKE_EVANS.number());
        assertTrue(evansBackups.isEmpty());

        // getBackups(QB, BlaineGabbert) -> [KyleTrask]
        List<Player> gabbertBackups = service.getBackups(TEAM_CODE, "QB", BLAINE_GABBERT.number());
        assertEquals(1, gabbertBackups.size());
        assertEquals(2, gabbertBackups.get(0).number());

        // getBackups(QB, KyleTrask) -> []
        List<Player> traskBackups = service.getBackups(TEAM_CODE, "QB", KYLE_TRASK.number());
        assertTrue(traskBackups.isEmpty());

        // removePlayerFromDepthChart(LWR, MikeEvans) -> MikeEvans
        Optional<Player> removed = service.removePlayerFromDepthChart(TEAM_CODE, "LWR", MIKE_EVANS.number());
        assertTrue(removed.isPresent());
        assertEquals(13, removed.get().number());

        // After removal: LWR is now [JaelonDarden, ScottMiller]
        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        List<Player> lwrPlayers = chart.positions().get("LWR");
        assertEquals(2, lwrPlayers.size());
        assertEquals(1, lwrPlayers.get(0).number());
        assertEquals(10, lwrPlayers.get(1).number());
    }

    @Test
    @DisplayName("domainModel: Player jersey zero is accepted by engine")
    void domainModel_playerWithNumberZeroCanBeAdded() {
        service.addPlayerToDepthChart(TEAM_CODE, "QB", new Player(0, "Zero"), 0);
        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        assertEquals(0, chart.positions().get("QB").get(0).number());
    }

    @Test
    @DisplayName("domainModel: Player rejects negative number")
    void domainModel_playerNegativeNumberThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Player(-1, "A"));
    }

    @Test
    @DisplayName("domainModel: Player rejects blank name")
    void domainModel_playerBlankNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Player(1, "   "));
    }

    @Test
    @DisplayName("domainModel: Player rejects null number")
    void domainModel_playerNullNumberThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Player(null, "Test Player"));
    }

    @Test
    @DisplayName("domainModel: Player rejects null name")
    void domainModel_playerNullNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Player(12, null));
    }

    @Test
    @DisplayName("domainModel: Position rejects invalid definitions")
    void domainModel_positionRejectsInvalidDefinition() {
        assertThrows(IllegalArgumentException.class,
                () -> new Position("", "Quarterback", "OFFENSE", "NFL", 99));
        assertThrows(IllegalArgumentException.class,
                () -> new Position("X", "", "OFFENSE", "NFL", 99));
    }

    @Test
    @DisplayName("domainModel: Sport rejects invalid definitions")
    void domainModel_sportRejectsInvalidDefinition() {
        assertThrows(IllegalArgumentException.class, () -> new Sport("", "Name"));
    }

    @Test
    @DisplayName("domainModel: Team rejects invalid definitions")
    void domainModel_teamRejectsInvalidDefinition() {
        Sport nfl = sportService.findByCode("NFL").orElseThrow();
        assertThrows(IllegalArgumentException.class,
                () -> new Team("", "Buccaneers", nfl));
        assertThrows(IllegalArgumentException.class,
                () -> new Team("TB", "", nfl));
        assertThrows(IllegalArgumentException.class,
                () -> new Team("XX", "Name", null));
    }

    @Test
    @DisplayName("domainModel: getFullDepthChart returns DepthChart tied to catalog team identity")
    void domainModel_fullChartReflectsTeamFromCatalog() {
        DepthChart chart = service.getFullDepthChart(TEAM_CODE);
        assertEquals(TEAM_CODE, chart.team().code());
        assertEquals("Buccaneers", chart.team().name());
        assertFalse(chart.positions().isEmpty());
    }

    @Test
    @DisplayName("domainModel: DepthChart rejects null team")
    void domainModel_depthChartRejectsNullTeam() {
        assertThrows(IllegalArgumentException.class, () -> new DepthChart(null, Map.of()));
    }

    @Test
    @DisplayName("domainModel: DepthChart rejects null positions map")
    void domainModel_depthChartRejectsNullPositions() {
        Sport nfl = sportService.findByCode("NFL").orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> new DepthChart(new Team("TB", "Buccaneers", nfl), null));
    }
}
