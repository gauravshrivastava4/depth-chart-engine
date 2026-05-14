package com.fanduel.challenge.depthchart.model;

import com.fanduel.challenge.depthchart.exception.InvalidDepthException;
import com.fanduel.challenge.player.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Manages the ordered player list at a single position (e.g., QB, RB).
 * Handles insertion with shifting, removal with promotion, and backup retrieval.
 * All operations are synchronized internally — callers don't need external locking.
 * Index 0 is the starter; higher indices are backups.
 */
public final class DepthChartPosition {

    // Mutable internal state — never exposed directly. All access is synchronized
    // on this list, keeping synchronization ownership fully encapsulated and position-scoped.
    private final List<Player> players;

    public DepthChartPosition() {
        this.players = new ArrayList<>();
    }

    /**
     * Adds a player at the given depth. If the player already exists here,
     * they are moved to the new depth. Null depth appends to end.
     *
     * @return the actual depth where the player was placed
     */
    public int add(final Player player, final Integer depth) {
        synchronized (players) {
            final boolean alreadyPresent = findIndex(player.number()) >= 0;
            validateDepth(depth, alreadyPresent);
            removeByNumber(player.number());
            return insertAtDepth(player, depth);
        }
    }

    /** Removes a player by jersey number. Returns empty if not found. */
    public Optional<Player> remove(final Integer playerNumber) {
        synchronized (players) {
            final int index = findIndex(playerNumber);
            if (index < 0) {
                return Optional.empty();
            }
            return Optional.of(players.remove(index));
        }
    }

    /** Returns all players below the given player (backups). Empty if not found. */
    public List<Player> getBackups(final Integer playerNumber) {
        synchronized (players) {
            final int index = findIndex(playerNumber);
            if (index < 0 || index >= players.size() - 1) {
                return Collections.emptyList();
            }
            return List.copyOf(players.subList(index + 1, players.size()));
        }
    }

    /** Returns the 0-indexed depth of a player, or -1 if not found. */
    public int getDepth(final Integer playerNumber) {
        synchronized (players) {
            return findIndex(playerNumber);
        }
    }

    /** Returns an immutable snapshot of all players in depth order. */
    public List<Player> snapshot() {
        synchronized (players) {
            return List.copyOf(players);
        }
    }

    /** Number of players in this player list. */
    public int size() {
        synchronized (players) {
            return players.size();
        }
    }

    /** True if this player list is empty. */
    public boolean isEmpty() {
        synchronized (players) {
            return players.isEmpty();
        }
    }

    private void validateDepth(final Integer depth, final boolean alreadyPresent) {
        if (depth == null) {
            return;
        }
        if (depth < 0) {
            throw new InvalidDepthException("Depth cannot be negative: " + depth);
        }
        final int effectiveSize = alreadyPresent ? players.size() - 1 : players.size();
        if (depth > effectiveSize) {
            throw new InvalidDepthException(
                    String.format("Depth %d exceeds current list size %d. Use depth=%d to append or omit depth entirely.",
                            depth, effectiveSize, effectiveSize));
        }
    }

    private void removeByNumber(final Integer playerNumber) {
        final int index = findIndex(playerNumber);
        if (index >= 0) {
            players.remove(index);
        }
    }

    private int insertAtDepth(final Player player, final Integer depth) {
        if (depth == null) {
            players.add(player);
            return players.size() - 1;
        }
        players.add(depth, player);
        return depth;
    }

    private int findIndex(final Integer playerNumber) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).number().equals(playerNumber)) {
                return i;
            }
        }
        return -1;
    }
}
