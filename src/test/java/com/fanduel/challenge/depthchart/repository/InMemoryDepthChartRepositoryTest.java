package com.fanduel.challenge.depthchart.repository;

import com.fanduel.challenge.depthchart.model.DepthChartPosition;
import com.fanduel.challenge.depthchart.model.TeamPositionKey;
import com.fanduel.challenge.player.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InMemoryDepthChartRepository}.
 */
class InMemoryDepthChartRepositoryTest {

    private InMemoryDepthChartRepository repository;

    private static final TeamPositionKey TB_QB = new TeamPositionKey("TB", "QB");
    private static final TeamPositionKey TB_RB = new TeamPositionKey("TB", "RB");
    private static final TeamPositionKey KC_QB = new TeamPositionKey("KC", "QB");
    private static final Player TOM_BRADY = new Player(12, "Tom Brady");
    private static final Player BLAINE_GABBERT = new Player(11, "Blaine Gabbert");

    @BeforeEach
    void setUp() {
        repository = new InMemoryDepthChartRepository();
    }

    @Test
    @DisplayName("get: should return null for non-existent key")
    void get_shouldReturnNullForNonExistent() {
        assertNull(repository.get(TB_QB));
    }

    @Test
    @DisplayName("get: should return position when exists")
    void get_shouldReturnPositionWhenExists() {
        DepthChartPosition position = repository.getOrCreate(TB_QB);
        position.add(TOM_BRADY, 0);

        DepthChartPosition result = repository.get(TB_QB);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TOM_BRADY, result.snapshot().get(0));
    }

    @Test
    @DisplayName("getOrCreate: should create new position if not exists")
    void getOrCreate_shouldCreateNewPositionIfNotExists() {
        DepthChartPosition position = repository.getOrCreate(TB_QB);

        assertNotNull(position);
        assertTrue(position.isEmpty());
    }

    @Test
    @DisplayName("getOrCreate: should return same position on subsequent calls")
    void getOrCreate_shouldReturnSamePositionOnSubsequentCalls() {
        DepthChartPosition first = repository.getOrCreate(TB_QB);
        first.add(TOM_BRADY, 0);

        DepthChartPosition second = repository.getOrCreate(TB_QB);

        assertSame(first, second);
        assertEquals(1, second.size());
    }

    @Test
    @DisplayName("getOrCreate: should create separate positions for different keys")
    void getOrCreate_shouldCreateSeparatePositionsForDifferentKeys() {
        DepthChartPosition tbQb = repository.getOrCreate(TB_QB);
        DepthChartPosition tbRb = repository.getOrCreate(TB_RB);
        DepthChartPosition kcQb = repository.getOrCreate(KC_QB);

        tbQb.add(TOM_BRADY, 0);

        assertEquals(1, tbQb.size());
        assertEquals(0, tbRb.size());
        assertEquals(0, kcQb.size());
    }

    @Test
    @DisplayName("getKeysForTeam: should return empty set for no keys")
    void getKeysForTeam_shouldReturnEmptySetForNoKeys() {
        Set<TeamPositionKey> keys = repository.getKeysForTeam("TB");

        assertTrue(keys.isEmpty());
    }

    @Test
    @DisplayName("getKeysForTeam: should return only keys for specified team")
    void getKeysForTeam_shouldReturnOnlyKeysForSpecifiedTeam() {
        repository.getOrCreate(TB_QB);
        repository.getOrCreate(TB_RB);
        repository.getOrCreate(KC_QB);

        Set<TeamPositionKey> tbKeys = repository.getKeysForTeam("TB");
        Set<TeamPositionKey> kcKeys = repository.getKeysForTeam("KC");

        assertEquals(2, tbKeys.size());
        assertTrue(tbKeys.contains(TB_QB));
        assertTrue(tbKeys.contains(TB_RB));

        assertEquals(1, kcKeys.size());
        assertTrue(kcKeys.contains(KC_QB));
    }

    @Test
    @DisplayName("getKeysForTeam: should be case-sensitive")
    void getKeysForTeam_shouldBeCaseSensitive() {
        repository.getOrCreate(TB_QB);

        assertEquals(1, repository.getKeysForTeam("TB").size());
        assertEquals(0, repository.getKeysForTeam("tb").size());
    }

    @Test
    @DisplayName("clear: should remove all entries")
    void clear_shouldRemoveAllEntries() {
        repository.getOrCreate(TB_QB).add(TOM_BRADY, 0);
        repository.getOrCreate(TB_RB).add(BLAINE_GABBERT, 0);
        repository.getOrCreate(KC_QB);

        repository.clear();

        assertNull(repository.get(TB_QB));
        assertNull(repository.get(TB_RB));
        assertNull(repository.get(KC_QB));
        assertTrue(repository.getKeysForTeam("TB").isEmpty());
        assertTrue(repository.getKeysForTeam("KC").isEmpty());
    }

    @Test
    @DisplayName("clear: should allow adding after clear")
    void clear_shouldAllowAddingAfterClear() {
        repository.getOrCreate(TB_QB).add(TOM_BRADY, 0);
        repository.clear();

        DepthChartPosition newPosition = repository.getOrCreate(TB_QB);
        newPosition.add(BLAINE_GABBERT, 0);

        assertEquals(1, repository.get(TB_QB).size());
        assertEquals(BLAINE_GABBERT, repository.get(TB_QB).snapshot().get(0));
    }

    @Test
    @DisplayName("remove: should remove position entry from storage")
    void remove_shouldRemovePositionEntry() {
        repository.getOrCreate(TB_QB).add(TOM_BRADY, 0);
        repository.getOrCreate(TB_RB).add(BLAINE_GABBERT, 0);

        repository.remove(TB_QB);

        assertNull(repository.get(TB_QB));
        assertNotNull(repository.get(TB_RB));
        assertEquals(1, repository.getKeysForTeam("TB").size());
    }

    @Test
    @DisplayName("remove: should be no-op for non-existent key")
    void remove_shouldBeNoOpForNonExistentKey() {
        repository.getOrCreate(TB_QB).add(TOM_BRADY, 0);

        repository.remove(KC_QB);

        assertNotNull(repository.get(TB_QB));
    }

    @Test
    @DisplayName("validation: rejects blank team code in key")
    void validation_rejectsBlankTeamCode() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.getOrCreate(new TeamPositionKey("", "QB")));
        assertThrows(IllegalArgumentException.class,
                () -> repository.getOrCreate(new TeamPositionKey("   ", "QB")));
    }

    @Test
    @DisplayName("validation: rejects blank position code in key")
    void validation_rejectsBlankPositionCode() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.getOrCreate(new TeamPositionKey("TB", "")));
        assertThrows(IllegalArgumentException.class,
                () -> repository.getOrCreate(new TeamPositionKey("TB", "   ")));
    }

    @Test
    @DisplayName("validation: key equality uses both fields")
    void validation_keyEqualityUsesBothFields() {
        TeamPositionKey key1 = new TeamPositionKey("TB", "QB");
        TeamPositionKey key2 = new TeamPositionKey("TB", "QB");
        TeamPositionKey key3 = new TeamPositionKey("TB", "RB");

        assertEquals(key1, key2);
        assertNotEquals(key1, key3);
        assertEquals(key1.hashCode(), key2.hashCode());
    }
}
