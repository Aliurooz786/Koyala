package com.koyala.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "koyala.ai")
public class KoyalaAiProperties {

    /**
     * LLM call timeout in milliseconds.
     */
    private long timeoutMs = 60_000L;

    /**
     * Number of retries after the initial attempt (MVP = 1 → 2 total attempts).
     */
    private int maxRetries = 1;

    /**
     * Fixed backoff between retries in milliseconds.
     */
    private long retryBackoffMs = 750L;
}
