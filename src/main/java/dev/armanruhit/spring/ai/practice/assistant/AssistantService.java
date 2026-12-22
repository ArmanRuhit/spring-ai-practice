package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import dev.armanruhit.spring.ai.practice.catalog.CatalogService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class AssistantService {
    
    private final ChatClient chatClient;
    private final ChatClient statelessChatClient;
    private final CatalogService catalogService;

    String chat(String message, String sessionKey, String username) {
        return chatClient.prompt()
                    .user(message)
                    .system(system -> system.param("username", username))
                    .advisors(SessionAdvisors.session(sessionKey))
                    .call()
                    .content();
    }

    String draft(String brief, String username) {
        String catalogue = catalogService.describeAll();

        return statelessChatClient.prompt()
                    .system(system -> system.param("username", username)).user(user -> user.text("""
                        Draft one product for this brief: {brief}
                        Existing catalogue: {catalogue}
                        Return a title, a short description a price in cents, and 2 to 4 tags.
                    """).param("brief", brief).param("catalogue", catalogue))
                    .call()
                    .content();
    }
}
