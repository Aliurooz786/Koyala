package com.koyala.ai;

/**
 * Sole LLM boundary for Koyala. Controllers/services must use this facade, not ChatClient directly.
 */
public interface LlmClient {

    /**
     * Completes a chat turn with system + user messages.
     *
     * @param systemPrompt system role content
     * @param userPrompt   user role content
     * @return assistant text (may be empty)
     */
    String complete(String systemPrompt, String userPrompt);
}
