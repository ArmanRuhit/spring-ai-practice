package dev.armanruhit.spring.ai.practice.assistant;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.armanruhit.spring.ai.practice.knowledge.ProductKnowledge;

@Configuration(proxyBeanMethods = false)
class AssistantConfig {

        private final UsageRecorder usageRecorder;

        AssistantConfig(UsageRecorder usageRecorder) {
                this.usageRecorder = usageRecorder;
        }

        SafeGuardAdvisor safeGuardAdvisor = SafeGuardAdvisor.builder()
                        .sensitiveWords(List.of("password", "credit card")).failureResponse("I can't help with that.")
                        .build();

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
                                                                                WindowCompactionStrategy.builder()
                                                                                                .lastTurns(10).build())
                                                                .build())
                                .defaultAdvisors(new TokenUsageAdvisor(usageRecorder))
                                .defaultAdvisors(safeGuardAdvisor)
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
                                .defaultAdvisors(new TokenUsageAdvisor(usageRecorder))
                                .defaultAdvisors(safeGuardAdvisor)
                                .build();
        }

        @Bean
        RetrievalAugmentationAdvisor productRagAdvisor(ProductKnowledge knowledge) {
                return RetrievalAugmentationAdvisor.builder()
                                .documentRetriever(knowledge.retriever())
                                .queryAugmenter(ContextualQueryAugmenter.builder()
                                .allowEmptyContext(false).build())
                                .build();
        }
}
