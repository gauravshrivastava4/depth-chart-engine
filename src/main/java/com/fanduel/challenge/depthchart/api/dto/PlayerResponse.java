package com.fanduel.challenge.depthchart.api.dto;

import com.fanduel.challenge.player.model.Player;

/**
 * HTTP response body for a player on the depth chart.
 */
public record PlayerResponse(
        Integer number,
        String name
) {
    public static PlayerResponse from(final Player player) {
        return new PlayerResponse(player.number(), player.name());
    }
}
