package com.koyala.unit.ai;

import com.koyala.ai.KoyalaAiProperties;
import com.koyala.ai.LlmRetryPolicy;
import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LlmRetryPolicyTest {

    private LlmRetryPolicy retryPolicy;

    @BeforeEach
    void setUp() {
        KoyalaAiProperties properties = new KoyalaAiProperties();
        properties.setMaxRetries(1);
        properties.setRetryBackoffMs(10L);
        retryPolicy = new LlmRetryPolicy(properties);
    }

    @Test
    void retriesOnceOnTransientFailureThenSucceeds() {
        AtomicInteger attempts = new AtomicInteger();

        String result = retryPolicy.execute(() -> {
            if (attempts.getAndIncrement() == 0) {
                throw new ApiException(ErrorCode.LLM_UNAVAILABLE, "timeout from provider");
            }
            return "ok";
        });

        assertThat(result).isEqualTo("ok");
        assertThat(attempts.get()).isEqualTo(2);
    }

    @Test
    void doesNotRetryMissingApiKey() {
        AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> retryPolicy.execute(() -> {
            attempts.incrementAndGet();
            throw new ApiException(
                    ErrorCode.LLM_UNAVAILABLE,
                    "OpenAI API key is not configured. Set OPENAI_API_KEY.");
        }))
                .isInstanceOf(ApiException.class);

        assertThat(attempts.get()).isEqualTo(1);
    }

    @Test
    void failsAfterExhaustingRetries() {
        AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> retryPolicy.execute(() -> {
            attempts.incrementAndGet();
            throw new ApiException(ErrorCode.LLM_UNAVAILABLE, "503 service unavailable");
        }))
                .isInstanceOf(ApiException.class);

        assertThat(attempts.get()).isEqualTo(2);
    }
}
