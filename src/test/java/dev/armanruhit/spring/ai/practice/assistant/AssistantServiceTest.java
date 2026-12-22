package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import dev.armanruhit.spring.ai.practice.StubChatModel;
import dev.armanruhit.spring.ai.practice.TestAiConfig;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;


@SpringBootTest
@Import(TestAiConfig.class)
class AssistantServiceTest {
    
    @Autowired
    AssistantService assistantService;

    @Autowired
    StubChatModel model;

    @Test
    void sendsTheSystemPromptAndUserMessage() {
        model.enqueue("Keyboard and Mouse are in stock.");

        String answer = assistantService.chat("What is in the catalogue?", "ada@example.com:test", "ada@example.com");

        assertThat(answer).isEqualTo("Keyboard and Mouse are in stock.");
        assertThat(model.prompts).hasSize(1);
        assertThat(model.prompts.getFirst().getInstructions().toString())
                .contains("ada@example.com")
                .contains("Product Assistant")
                .contains("What is in the catalogue?");
    }
}
