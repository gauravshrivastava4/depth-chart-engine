package com.fanduel.challenge.depthchart.model;

import com.fanduel.challenge.depthchart.exception.InvalidDepthException;
import com.fanduel.challenge.player.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DepthChartPosition}.
 */
class DepthChartPositionTest {

    private DepthChartPosition position;

    private static final Player TOM_BRADY = new Player(12, "Tom Brady");
    private static final Player BLAINE_GABBERT = new Player(11, "Blaine Gabbert");
    private static final Player KYLE_TRASK = new Player(2, "Kyle Trask");

    @BeforeEach
    void setUp() {
        position = new DepthChartPosition();
    }

    @Nested
    @DisplayName("add()")
    class AddTests {

        @Test
        @DisplayName("add to empty position creates starter")
        void addToEmptyCreatesStarter() {
            position.add(TOM_BRADY, 0);

            assertEquals(1, position.size());
            assertEquals(TOM_BRADY, position.snapshot().get(0));
        }

        @Test
        @DisplayName("add with null depth appends to end")
        void addWithNullDepthAppends() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, null);

            List<Player> players = position.snapshot();
            assertEquals(2, players.size());
            assertEquals(TOM_BRADY, players.get(0));
            assertEquals(BLAINE_GABBERT, players.get(1));
        }

        @Test
        @DisplayName("add at beginning shifts others down")
        void addAtBeginningShiftsDown() {
            position.add(BLAINE_GABBERT, 0);
            position.add(KYLE_TRASK, 1);

            position.add(TOM_BRADY, 0);

            List<Player> players = position.snapshot();
            assertEquals(3, players.size());
            assertEquals(TOM_BRADY, players.get(0));
            assertEquals(BLAINE_GABBERT, players.get(1));
            assertEquals(KYLE_TRASK, players.get(2));
        }

        @Test
        @DisplayName("add existing player moves to new depth")
        void addExistingPlayerMovesToNewDepth() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            position.add(TOM_BRADY, null);

            List<Player> players = position.snapshot();
            assertEquals(3, players.size());
            assertEquals(BLAINE_GABBERT, players.get(0));
            assertEquals(KYLE_TRASK, players.get(1));
            assertEquals(TOM_BRADY, players.get(2));
        }

        @Test
        @DisplayName("add with depth exceeding size throws InvalidDepthException")
        void addWithDepthExceedingSizeThrows() {
            position.add(TOM_BRADY, 0);

            InvalidDepthException ex = assertThrows(InvalidDepthException.class,
                    () -> position.add(BLAINE_GABBERT, 5));

            assertTrue(ex.getMessage().contains("exceeds"));
        }

        @Test
        @DisplayName("add with negative depth throws InvalidDepthException")
        void addWithNegativeDepthThrows() {
            InvalidDepthException ex = assertThrows(InvalidDepthException.class,
                    () -> position.add(TOM_BRADY, -1));

            assertTrue(ex.getMessage().contains("negative"));
        }

        @Test
        @DisplayName("add at depth equal to size appends to end")
        void addAtDepthEqualToSizeAppends() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);

            List<Player> players = position.snapshot();
            assertEquals(2, players.size());
            assertEquals(BLAINE_GABBERT, players.get(1));
        }
    }

    @Nested
    @DisplayName("remove()")
    class RemoveTests {

        @Test
        @DisplayName("remove existing player returns player")
        void removeExistingReturnsPlayer() {
            position.add(TOM_BRADY, 0);

            Optional<Player> removed = position.remove(TOM_BRADY.number());

            assertTrue(removed.isPresent());
            assertEquals(TOM_BRADY.number(), removed.get().number());
            assertTrue(position.isEmpty());
        }

        @Test
        @DisplayName("remove non-existent player returns empty")
        void removeNonExistentReturnsEmpty() {
            position.add(TOM_BRADY, 0);

            Optional<Player> removed = position.remove(99);

            assertTrue(removed.isEmpty());
            assertEquals(1, position.size());
        }

        @Test
        @DisplayName("remove from empty position returns empty")
        void removeFromEmptyReturnsEmpty() {
            Optional<Player> removed = position.remove(12);

            assertTrue(removed.isEmpty());
        }

        @Test
        @DisplayName("remove promotes remaining players")
        void removePromotesRemainingPlayers() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            position.remove(TOM_BRADY.number());

            List<Player> players = position.snapshot();
            assertEquals(2, players.size());
            assertEquals(BLAINE_GABBERT, players.get(0));
            assertEquals(KYLE_TRASK, players.get(1));
        }
    }

    @Nested
    @DisplayName("getBackups()")
    class GetBackupsTests {

        @Test
        @DisplayName("getBackups returns all players after given player")
        void getBackupsReturnsPlayersAfter() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            List<Player> backups = position.getBackups(TOM_BRADY.number());

            assertEquals(2, backups.size());
            assertEquals(BLAINE_GABBERT, backups.get(0));
            assertEquals(KYLE_TRASK, backups.get(1));
        }

        @Test
        @DisplayName("getBackups for last player returns empty")
        void getBackupsForLastReturnsEmpty() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);

            List<Player> backups = position.getBackups(BLAINE_GABBERT.number());

            assertTrue(backups.isEmpty());
        }

        @Test
        @DisplayName("getBackups for non-existent player returns empty")
        void getBackupsForNonExistentReturnsEmpty() {
            position.add(TOM_BRADY, 0);

            List<Player> backups = position.getBackups(99);

            assertTrue(backups.isEmpty());
        }

        @Test
        @DisplayName("getBackups returns immutable list")
        void getBackupsReturnsImmutableList() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);

            List<Player> backups = position.getBackups(TOM_BRADY.number());

            assertThrows(UnsupportedOperationException.class,
                    () -> backups.add(KYLE_TRASK));
        }
    }

    @Nested
    @DisplayName("snapshot()")
    class SnapshotTests {

        @Test
        @DisplayName("snapshot returns immutable copy")
        void snapshotReturnsImmutableCopy() {
            position.add(TOM_BRADY, 0);

            List<Player> players = position.snapshot();

            assertThrows(UnsupportedOperationException.class,
                    () -> players.add(BLAINE_GABBERT));
        }

        @Test
        @DisplayName("snapshot is independent of subsequent mutations")
        void snapshotIsIndependent() {
            position.add(TOM_BRADY, 0);
            List<Player> snapshot = position.snapshot();

            position.add(BLAINE_GABBERT, 1);

            assertEquals(1, snapshot.size());
            assertEquals(2, position.size());
        }
    }

    @Nested
    @DisplayName("Player Movement Edge Cases")
    class MovementTests {

        @Test
        @DisplayName("move player upward (to lower depth index)")
        void movePlayerUpward() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            int newDepth = position.add(KYLE_TRASK, 0);

            assertEquals(0, newDepth);
            List<Player> players = position.snapshot();
            assertEquals(KYLE_TRASK, players.get(0));
            assertEquals(TOM_BRADY, players.get(1));
            assertEquals(BLAINE_GABBERT, players.get(2));
        }

        @Test
        @DisplayName("move player downward (to higher depth index)")
        void movePlayerDownward() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            int newDepth = position.add(TOM_BRADY, 2);

            assertEquals(2, newDepth);
            List<Player> players = position.snapshot();
            assertEquals(BLAINE_GABBERT, players.get(0));
            assertEquals(KYLE_TRASK, players.get(1));
            assertEquals(TOM_BRADY, players.get(2));
        }

        @Test
        @DisplayName("move player to same depth is idempotent")
        void movePlayerToSameDepth() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            int newDepth = position.add(BLAINE_GABBERT, 1);

            assertEquals(1, newDepth);
            List<Player> players = position.snapshot();
            assertEquals(TOM_BRADY, players.get(0));
            assertEquals(BLAINE_GABBERT, players.get(1));
            assertEquals(KYLE_TRASK, players.get(2));
        }

        @Test
        @DisplayName("move player to append position")
        void movePlayerToAppendPosition() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            int newDepth = position.add(TOM_BRADY, null);

            assertEquals(2, newDepth);
            List<Player> players = position.snapshot();
            assertEquals(BLAINE_GABBERT, players.get(0));
            assertEquals(KYLE_TRASK, players.get(1));
            assertEquals(TOM_BRADY, players.get(2));
        }

        @Test
        @DisplayName("move starter to end promotes all backups")
        void moveStarterToEndPromotesAll() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);

            position.add(TOM_BRADY, null);

            assertEquals(0, position.getDepth(BLAINE_GABBERT.number()));
            assertEquals(1, position.getDepth(TOM_BRADY.number()));
        }

        @Test
        @DisplayName("move beyond valid range after removal throws exception")
        void moveBeyondValidRangeThrows() {
            position.add(TOM_BRADY, 0);
            position.add(BLAINE_GABBERT, 1);
            position.add(KYLE_TRASK, 2);

            InvalidDepthException ex = assertThrows(InvalidDepthException.class,
                    () -> position.add(TOM_BRADY, 3));

            assertTrue(ex.getMessage().contains("exceeds"));
        }

        @Test
        @DisplayName("add returns correct depth for null depth")
        void addReturnsCorrectDepthForNull() {
            assertEquals(0, position.add(TOM_BRADY, null));
            assertEquals(1, position.add(BLAINE_GABBERT, null));
            assertEquals(2, position.add(KYLE_TRASK, null));
        }

        @Test
        @DisplayName("add returns correct depth for explicit depth")
        void addReturnsCorrectDepthForExplicit() {
            assertEquals(0, position.add(TOM_BRADY, 0));
            assertEquals(0, position.add(BLAINE_GABBERT, 0));
            assertEquals(1, position.add(KYLE_TRASK, 1));

            List<Player> players = position.snapshot();
            assertEquals(BLAINE_GABBERT, players.get(0));
            assertEquals(KYLE_TRASK, players.get(1));
            assertEquals(TOM_BRADY, players.get(2));
        }
    }
}
