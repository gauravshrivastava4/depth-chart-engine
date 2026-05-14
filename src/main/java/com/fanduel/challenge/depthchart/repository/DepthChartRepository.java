package com.fanduel.challenge.depthchart.repository;

import com.fanduel.challenge.depthchart.model.DepthChartPosition;
import com.fanduel.challenge.depthchart.model.TeamPositionKey;

import java.util.Set;

/**
 * Repository interface for depth chart storage.
 * Implementations can be swapped (in-memory, Redis, JPA) without changing service logic.
 */
public interface DepthChartRepository {

    /** Returns the player list for a position, or null if none exists. */
    DepthChartPosition get(final TeamPositionKey key);

    /** Returns the player list for a position, creating an empty one if needed. Never null. */
    DepthChartPosition getOrCreate(final TeamPositionKey key);

    /** Returns all position keys that have depth chart data for a given team. */
    Set<TeamPositionKey> getKeysForTeam(final String teamCode);

    /** Removes a single position's depth chart from the store. */
    void remove(final TeamPositionKey key);

    /** Clears all depth chart data. Primarily for testing. */
    void clear();
}
