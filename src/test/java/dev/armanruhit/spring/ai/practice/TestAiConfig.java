package dev.armanruhit.spring.ai.practice;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestAiConfig {
    
    @Bean
    @Primary
    StubChatModel stubChatModel() {
        return new StubChatModel();
    }

    @Bean
    @Primary
    EmbeddingModel stubEmbeddingModel() {
        return new StubEmbeddingModel();
    }
}
