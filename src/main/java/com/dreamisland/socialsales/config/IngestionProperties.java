package com.dreamisland.socialsales.config;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param idempotencyTtl how long the Redis idempotency key for an event is kept
 */
@Validated
@ConfigurationProperties(prefix = "ingestion")
public record IngestionProperties(@NotNull Duration idempotencyTtl) {
}
