package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class AssistantConfig {

    @Bean
    ChatClient assistantChatClient(ChatClient.Builder builder, SessionService sessionService) {
        return builder
                .defaultSystem("""
                        You are the Product Assistant for the Northwind catalogue.
                        The caller is {username}.
                        Be concise. If you do not know, say so.
                        """)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .compaction(new TurnCountTrigger(20),
                                        WindowCompactionStrategy.builder().lastTurns(10).build())
                                .build())
                .build();
    }

    @Bean 
    ChatClient statelessChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                    You are the Product Assistant for the Northwind catalogue.
                    The caller is {username}.
                    Be concise, If you do not know, say so.
                    """)
                    .build();
    }
}
