package com.fanduel.challenge.depthchart.model;

/**
 * Composite key for depth chart storage.
 * Combines team code and position code to uniquely identify a position's player list.
 */
public record TeamPositionKey(
        String teamCode,
        String positionCode
) {
    public TeamPositionKey {
        if (teamCode == null || teamCode.isBlank()) {
            throw new IllegalArgumentException("Team code cannot be blank");
        }
        if (positionCode == null || positionCode.isBlank()) {
            throw new IllegalArgumentException("Position code cannot be blank");
        }
    }
}
