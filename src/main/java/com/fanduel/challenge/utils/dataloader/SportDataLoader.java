package com.fanduel.challenge.utils.dataloader;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.sport.service.SportService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class SportDataLoader {

    private static final Logger log = LoggerFactory.getLogger(SportDataLoader.class);
    private static final String CONFIG_PATH = "config/sports.json";

    private final SportService sportService;
    private final ObjectMapper objectMapper;

    public SportDataLoader(final SportService sportService, final ObjectMapper objectMapper) {
        this.sportService = sportService;
        this.objectMapper = objectMapper;
    }

    public int load() {
        return load(CONFIG_PATH);
    }

    public int load(final String resourcePath) {
        final ClassPathResource resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            log.info("Sports config not found at '{}', skipping", resourcePath);
            return 0;
        }

        try (final InputStream is = resource.getInputStream()) {
            final JsonNode root = objectMapper.readTree(is);
            if (root == null || !root.isArray()) {
                log.info("Sports config at '{}' is empty or not an array, skipping", resourcePath);
                return 0;
            }

            int loaded = 0;
            for (final JsonNode node : root) {
                try {
                    final String code = node.get("code").asText();
                    final String name = node.get("name").asText();
                    sportService.createSport(code, name);
                    loaded++;
                } catch (DuplicateResourceException e) {
                    log.debug("Sport already exists, skipping: {}", e.getMessage());
                } catch (Exception e) {
                    log.warn("Failed to load sport entry: {}", e.getMessage());
                }
            }
            return loaded;
        } catch (IOException e) {
            log.warn("Failed to read sports config from '{}': {}", resourcePath, e.getMessage());
            return 0;
        }
    }
}
