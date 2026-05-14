package com.fanduel.challenge.position.model;

/**
 * Lightweight position definition.
 * Configuration-driven - positions are loaded at bootstrap and vary by sport.
 * Category is a string to support flexible categorization across sports.
 */
public record Position(
        String code,
        String name,
        String category,
        String sportCode,
        int displayOrder
) {
    public Position {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Position code cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Position name cannot be blank");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Position category cannot be blank");
        }
        if (sportCode == null || sportCode.isBlank()) {
            throw new IllegalArgumentException("Sport code cannot be blank");
        }
    }
}
