package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class AssistantService {
    
    private final ChatClient chatClient;

    String chat(String message, String username) {
        return chatClient.prompt()
                    .user(message)
                    .system(system -> system.param("username", username))
                    .call()
                    .content();
    }
}
