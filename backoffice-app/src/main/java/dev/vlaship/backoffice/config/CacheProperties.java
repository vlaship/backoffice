package dev.vlaship.backoffice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("cache")
public record CacheProperties(Map<String, CacheEntryConfig> entries) {

    public CacheProperties {
        if (entries == null) entries = Map.of();
    }

    public record CacheEntryConfig(Duration l1Ttl, Duration l2Ttl) {}
}
