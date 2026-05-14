package com.fanduel.challenge.depthchart.model;

import com.fanduel.challenge.player.model.Player;
import com.fanduel.challenge.team.model.Team;

import java.util.List;
import java.util.Map;

/**
 * Read snapshot of a team's depth chart: ordered position codes mapped to players at each spot.
 */
public record DepthChart(
        Team team,
        Map<String, List<Player>> positions
) {
    public DepthChart {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null");
        }
        if (positions == null) {
            throw new IllegalArgumentException("Positions map cannot be null");
        }
    }
}
