package com.fanduel.challenge.utils.dataloader;

import com.fanduel.challenge.position.service.PositionService;
import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class PositionDataLoader {

    private static final Logger log = LoggerFactory.getLogger(PositionDataLoader.class);
    private static final String CONFIG_PATH = "config/positions.json";

    private final PositionService positionService;
    private final ObjectMapper objectMapper;

    public PositionDataLoader(final PositionService positionService, final ObjectMapper objectMapper) {
        this.positionService = positionService;
        this.objectMapper = objectMapper;
    }

    public int load() {
        return load(CONFIG_PATH);
    }

    public int load(final String resourcePath) {
        final ClassPathResource resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            log.info("Positions config not found at '{}', skipping", resourcePath);
            return 0;
        }

        try (final InputStream is = resource.getInputStream()) {
            final JsonNode root = objectMapper.readTree(is);
            if (root == null || !root.isArray()) {
                log.info("Positions config at '{}' is empty or not an array, skipping", resourcePath);
                return 0;
            }

            int loaded = 0;
            for (final JsonNode node : root) {
                try {
                    final String sportCode = node.get("sportCode").asText();
                    final String code = node.get("code").asText();
                    final String name = node.get("name").asText();
                    final String category = node.get("category").asText();
                    final int displayOrder = node.get("displayOrder").asInt();
                    positionService.createPosition(sportCode, code, name, category, displayOrder);
                    loaded++;
                } catch (DuplicateResourceException e) {
                    log.debug("Position already exists, skipping: {}", e.getMessage());
                } catch (Exception e) {
                    log.warn("Failed to load position entry: {}", e.getMessage());
                }
            }
            return loaded;
        } catch (IOException e) {
            log.warn("Failed to read positions config from '{}': {}", resourcePath, e.getMessage());
            return 0;
        }
    }
}
