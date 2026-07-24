package com.koyala.common.constants;

/**
 * Shared application constants for Module M0 and later modules.
 */
public final class AppConstants {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String DISCUSSION_ID_MDC_KEY = "discussionId";

    /** Suggested MVP cap (enforced in M3). */
    public static final int MAX_AGENTS_PER_TEAM = 10;

    public static final String API_BASE_PATH = "/api";

    private AppConstants() {
    }
}
