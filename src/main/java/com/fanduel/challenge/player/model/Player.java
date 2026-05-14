package com.fanduel.challenge.player.model;

/**
 * Immutable player representation.
 * Player number uniquely identifies a player within a team.
 */
public record Player(
        Integer number,
        String name
) {
    public Player {
        if (number == null || number < 0) {
            throw new IllegalArgumentException("Player number must be non-negative");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
    }
}
