package com.koyala.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiClientProperties {

    private final String apiKey;

    public OpenAiClientProperties(@Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    public boolean hasApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            return false;
        }
        String normalized = apiKey.trim().toLowerCase();
        return !"not-configured".equals(normalized)
                && !"changeme".equals(normalized)
                && !normalized.startsWith("sk-local");
    }
}
