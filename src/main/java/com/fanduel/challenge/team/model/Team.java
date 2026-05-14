package com.fanduel.challenge.team.model;

import com.fanduel.challenge.sport.model.Sport;

/**
 * Immutable team representation.
 * Team code (e.g., "TB" for Tampa Bay) uniquely identifies a team.
 */
public record Team(
        String code,
        String name,
        Sport sport
) {
    public Team {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Team code cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be blank");
        }
        if (sport == null) {
            throw new IllegalArgumentException("Sport cannot be null");
        }
    }
}
