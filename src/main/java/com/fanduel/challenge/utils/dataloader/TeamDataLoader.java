package com.fanduel.challenge.utils.dataloader;

import com.fanduel.challenge.shared.exception.DuplicateResourceException;
import com.fanduel.challenge.team.service.TeamService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class TeamDataLoader {

    private static final Logger log = LoggerFactory.getLogger(TeamDataLoader.class);
    private static final String CONFIG_PATH = "config/teams.json";

    private final TeamService teamService;
    private final ObjectMapper objectMapper;

    public TeamDataLoader(final TeamService teamService, final ObjectMapper objectMapper) {
        this.teamService = teamService;
        this.objectMapper = objectMapper;
    }

    public int load() {
        return load(CONFIG_PATH);
    }

    public int load(final String resourcePath) {
        final ClassPathResource resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            log.info("Teams config not found at '{}', skipping", resourcePath);
            return 0;
        }

        try (final InputStream is = resource.getInputStream()) {
            final JsonNode root = objectMapper.readTree(is);
            if (root == null || !root.isArray()) {
                log.info("Teams config at '{}' is empty or not an array, skipping", resourcePath);
                return 0;
            }

            int loaded = 0;
            for (final JsonNode node : root) {
                try {
                    final String sportCode = node.get("sportCode").asText();
                    final String code = node.get("code").asText();
                    final String name = node.get("name").asText();
                    teamService.createTeam(sportCode, code, name);
                    loaded++;
                } catch (DuplicateResourceException e) {
                    log.debug("Team already exists, skipping: {}", e.getMessage());
                } catch (Exception e) {
                    log.warn("Failed to load team entry: {}", e.getMessage());
                }
            }
            return loaded;
        } catch (IOException e) {
            log.warn("Failed to read teams config from '{}': {}", resourcePath, e.getMessage());
            return 0;
        }
    }
}
