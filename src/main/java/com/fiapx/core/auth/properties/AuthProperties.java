package com.fiapx.core.auth.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("app.auth")
public record AuthProperties(
        @DefaultValue("7d") Duration refreshExpiration,
        @DefaultValue("true") boolean cookieSecure) {
}
