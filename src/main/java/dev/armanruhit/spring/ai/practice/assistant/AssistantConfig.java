package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class AssistantConfig {
    
    @Bean
    ChatClient assistantChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                    You are the Product Assistant for the Northwind catalogue.
                    The caller is {username}.
                    Be concise. If you do not know, say so.
                    """)
                    .build();
    }
}
