package com.koyala.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KoyalaAiProperties.class)
public class AiConfig {

    /**
     * Builds the shared ChatClient from Spring AI auto-configuration.
     * Application code must call LLM only through {@link LlmClient}.
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
