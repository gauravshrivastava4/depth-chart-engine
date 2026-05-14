package com.fanduel.challenge.depthchart.service;

import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.player.model.Player;

import java.util.List;
import java.util.Optional;

/**
 * Core depth chart engine interface — a reusable, transport-independent
 * library for managing player depth charts.
 *
 * Players are identified by jersey number. Depth 0 is the starter,
 * null depth appends to end. All operations are thread-safe.
 */
public interface DepthChartService {

    /**
     * Adds a player at the given position and depth. Null depth appends to end.
     * If the player already exists here, they are moved to the new depth.
     */
    void addPlayerToDepthChart(String teamCode, String positionCode, Player player, Integer depth);

    /** Convenience overload — adds the player to the end of the position's player list. */
    default void addPlayerToDepthChart(String teamCode, String positionCode, Player player) {
        addPlayerToDepthChart(teamCode, positionCode, player, null);
    }

    /** Removes a player from the given position. Returns empty if not found. */
    Optional<Player> removePlayerFromDepthChart(String teamCode, String positionCode, Integer playerNumber);

    /** Returns all backups (lower-priority players) for the given player at a position. */
    List<Player> getBackups(String teamCode, String positionCode, Integer playerNumber);

    /** Returns the full depth chart for a team, positions ordered by display order. */
    DepthChart getFullDepthChart(String teamCode);
}
