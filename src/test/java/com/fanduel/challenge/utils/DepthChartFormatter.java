package com.fanduel.challenge.utils;

import com.fanduel.challenge.depthchart.model.DepthChart;

import java.util.stream.Collectors;

/**
 * Formats a {@link DepthChart} per the challenge spec, e.g.:
 * QB – (#12, Tom Brady), (#11, Blaine Gabbert)
 * Only positions with players are included.
 */
public final class DepthChartFormatter {

    private DepthChartFormatter() {}

    public static String format(final DepthChart chart) {
        return chart.positions().entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> entry.getKey() + " – " + entry.getValue().stream()
                        .map(p -> "(#" + p.number() + ", " + p.name() + ")")
                        .collect(Collectors.joining(", ")))
                .collect(Collectors.joining("\n", "", "\n"));
    }
}
