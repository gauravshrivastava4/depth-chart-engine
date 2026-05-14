package com.fanduel.challenge.depthchart.api.dto;

import com.fanduel.challenge.player.model.Player;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for adding a player to a depth chart position.
 */
public record AddPlayerRequest(
        @NotNull(message = "Player is required")
        @Valid
        PlayerInfo player,

        Integer depth
) {
    /** Converts to a domain Player. */
    public Player toPlayer() {
        return new Player(player.number(), player.name());
    }

    /** Nested player info (number + name). */
    public record PlayerInfo(
            @NotNull(message = "Player number is required")
            Integer number,

            @NotNull(message = "Player name is required")
            String name
    ) {}
}
