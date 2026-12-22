package dev.armanruhit.spring.ai.practice;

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
}
