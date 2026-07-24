package com.koyala.security.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "koyala.security.jwt")
public class JwtProperties {

    /**
     * HMAC signing secret. Required from M1 in prod; unused in M0 auth flow.
     */
    private String secret = "";

    /**
     * Access token TTL in milliseconds (default 24h).
     */
    private long expirationMs = 86_400_000L;
}
