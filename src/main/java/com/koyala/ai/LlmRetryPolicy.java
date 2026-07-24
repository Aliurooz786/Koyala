package com.koyala.ai;

import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * MVP retry policy: one retry on transient failures (ODD / HLD).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmRetryPolicy {

    private final KoyalaAiProperties properties;

    public <T> T execute(Supplier<T> action) {
        int maxRetries = Math.max(0, properties.getMaxRetries());
        int attempt = 0;
        RuntimeException lastFailure = null;

        while (attempt <= maxRetries) {
            try {
                return action.get();
            } catch (RuntimeException ex) {
                lastFailure = ex;
                if (!isRetryable(ex) || attempt >= maxRetries) {
                    throw wrapIfNeeded(ex);
                }
                attempt++;
                log.warn("Transient LLM failure (attempt {}/{}): {}",
                        attempt, maxRetries + 1, ex.getMessage());
                sleep(properties.getRetryBackoffMs());
            }
        }

        throw wrapIfNeeded(lastFailure != null
                ? lastFailure
                : new ApiException(ErrorCode.LLM_UNAVAILABLE, "LLM call failed"));
    }

    boolean isRetryable(Throwable ex) {
        if (ex == null) {
            return false;
        }
        if (ex instanceof ApiException apiException
                && apiException.getErrorCode() == ErrorCode.LLM_UNAVAILABLE) {
            String message = apiException.getMessage() == null ? "" : apiException.getMessage().toLowerCase();
            if (message.contains("api key is not configured")) {
                return false;
            }
            return true;
        }
        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        return message.contains("timeout")
                || message.contains("429")
                || message.contains("502")
                || message.contains("503")
                || message.contains("504")
                || message.contains("temporarily")
                || message.contains("rate limit");
    }

    private RuntimeException wrapIfNeeded(RuntimeException ex) {
        if (ex instanceof ApiException) {
            return ex;
        }
        return new ApiException(ErrorCode.LLM_UNAVAILABLE, "LLM call failed: " + ex.getMessage(), ex);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(Math.max(0, millis));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new ApiException(ErrorCode.LLM_UNAVAILABLE, "LLM retry interrupted", ie);
        }
    }
}
