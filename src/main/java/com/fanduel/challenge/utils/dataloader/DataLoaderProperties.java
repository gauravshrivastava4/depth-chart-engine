package com.fanduel.challenge.utils.dataloader;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "depthchart.data-loader")
public record DataLoaderProperties(boolean enabled) {
}
