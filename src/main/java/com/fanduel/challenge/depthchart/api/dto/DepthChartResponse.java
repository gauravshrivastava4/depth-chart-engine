package com.fanduel.challenge.depthchart.api.dto;

import com.fanduel.challenge.depthchart.model.DepthChart;
import com.fanduel.challenge.player.model.Player;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP response for the full depth chart.
 */
public record DepthChartResponse(
        String teamCode,
        String teamName,
        Map<String, List<PlayerResponse>> positions
) {
    public static DepthChartResponse from(final DepthChart depthChart) {
        final Map<String, List<PlayerResponse>> mapped = new LinkedHashMap<>();
        for (final Map.Entry<String, List<Player>> entry : depthChart.positions().entrySet()) {
            mapped.put(entry.getKey(), entry.getValue().stream().map(PlayerResponse::from).toList());
        }
        return new DepthChartResponse(depthChart.team().code(), depthChart.team().name(), Collections.unmodifiableMap(mapped));
    }
}
