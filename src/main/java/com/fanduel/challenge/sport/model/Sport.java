package com.fanduel.challenge.sport.model;

/**
 * Lightweight sport definition.
 * Configuration-driven - new sports can be added through bootstrap data
 * without code changes or recompilation.
 */
public record Sport(
        String code,
        String name
) {
    public Sport {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Sport code cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Sport name cannot be blank");
        }
    }
}
