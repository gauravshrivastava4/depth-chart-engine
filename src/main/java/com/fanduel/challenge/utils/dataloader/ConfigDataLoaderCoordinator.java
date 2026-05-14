package com.fanduel.challenge.utils.dataloader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(DataLoaderProperties.class)
public class ConfigDataLoaderCoordinator implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ConfigDataLoaderCoordinator.class);

    private final DataLoaderProperties properties;
    private final SportDataLoader sportDataLoader;
    private final TeamDataLoader teamDataLoader;
    private final PositionDataLoader positionDataLoader;
    private final DepthChartDataLoader depthChartDataLoader;

    public ConfigDataLoaderCoordinator(
            final DataLoaderProperties properties,
            final SportDataLoader sportDataLoader,
            final TeamDataLoader teamDataLoader,
            final PositionDataLoader positionDataLoader,
            final DepthChartDataLoader depthChartDataLoader) {
        this.properties = properties;
        this.sportDataLoader = sportDataLoader;
        this.teamDataLoader = teamDataLoader;
        this.positionDataLoader = positionDataLoader;
        this.depthChartDataLoader = depthChartDataLoader;
    }

    @Override
    public void run(final String... args) {
        if (!properties.enabled()) {
            log.info("Config data loader is disabled, starting with empty state");
            return;
        }

        log.info("Loading config data...");

        final int sports = sportDataLoader.load();
        final int teams = teamDataLoader.load();
        final int positions = positionDataLoader.load();
        final int depthChartEntries = depthChartDataLoader.load();

        log.info("Config data loading complete — {} sports, {} teams, {} positions, {} depth chart entries",
                sports, teams, positions, depthChartEntries);
    }
}
