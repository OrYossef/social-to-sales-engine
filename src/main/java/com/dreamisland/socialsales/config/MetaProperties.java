package com.dreamisland.socialsales.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Meta app credentials. Values come only from environment variables (META_APP_SECRET, META_VERIFY_TOKEN).
 */
@Validated
@ConfigurationProperties(prefix = "meta")
public record MetaProperties(@NotBlank String appSecret, @NotBlank String verifyToken) {

    @Override
    public String toString() {
        return "MetaProperties[appSecret=***, verifyToken=***]";
    }
}
