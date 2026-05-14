package com.fanduel.challenge.utils.dataloader;

import com.fanduel.challenge.depthchart.service.DepthChartService;
import com.fanduel.challenge.player.model.Player;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DepthChartDataLoader {

    private static final Logger log = LoggerFactory.getLogger(DepthChartDataLoader.class);
    private static final String CONFIG_PATH = "config/depth-charts.json";

    private final DepthChartService depthChartService;
    private final ObjectMapper objectMapper;

    public DepthChartDataLoader(final DepthChartService depthChartService, final ObjectMapper objectMapper) {
        this.depthChartService = depthChartService;
        this.objectMapper = objectMapper;
    }

    public int load() {
        return load(CONFIG_PATH);
    }

    public int load(final String resourcePath) {
        final ClassPathResource resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            log.info("Depth charts config not found at '{}', skipping", resourcePath);
            return 0;
        }

        try (final InputStream is = resource.getInputStream()) {
            final JsonNode root = objectMapper.readTree(is);
            if (root == null || !root.isArray()) {
                log.info("Depth charts config at '{}' is empty or not an array, skipping", resourcePath);
                return 0;
            }

            int loaded = 0;
            for (final JsonNode node : root) {
                try {
                    final String teamCode = node.get("teamCode").asText();
                    final String positionCode = node.get("positionCode").asText();
                    final JsonNode playerNode = node.get("player");
                    final int number = playerNode.get("number").asInt();
                    final String name = playerNode.get("name").asText();
                    final Integer depth = node.has("depth") && !node.get("depth").isNull()
                            ? node.get("depth").asInt() : null;

                    depthChartService.addPlayerToDepthChart(
                            teamCode, positionCode, new Player(number, name), depth);
                    loaded++;
                } catch (Exception e) {
                    log.warn("Failed to load depth chart entry: {}", e.getMessage());
                }
            }
            return loaded;
        } catch (IOException e) {
            log.warn("Failed to read depth charts config from '{}': {}", resourcePath, e.getMessage());
            return 0;
        }
    }
}
