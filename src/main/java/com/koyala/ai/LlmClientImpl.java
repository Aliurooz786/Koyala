package com.koyala.ai;

import com.koyala.exception.ApiException;
import com.koyala.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LlmClientImpl implements LlmClient {

    private final ChatClient chatClient;
    private final LlmRetryPolicy retryPolicy;
    private final OpenAiClientProperties openAiClientProperties;

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        if (!openAiClientProperties.hasApiKey()) {
            throw new ApiException(
                    ErrorCode.LLM_UNAVAILABLE,
                    "OpenAI API key is not configured. Set OPENAI_API_KEY.");
        }

        return retryPolicy.execute(() -> {
            try {
                String content = chatClient.prompt()
                        .system(systemPrompt == null ? "" : systemPrompt)
                        .user(userPrompt == null ? "" : userPrompt)
                        .call()
                        .content();
                return content == null ? "" : content;
            } catch (ApiException ex) {
                throw ex;
            } catch (Exception ex) {
                log.warn("LLM call failed: {}", ex.getMessage());
                throw new ApiException(
                        ErrorCode.LLM_UNAVAILABLE,
                        "LLM call failed: " + ex.getMessage(),
                        ex);
            }
        });
    }
}
