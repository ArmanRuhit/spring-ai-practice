package dev.armanruhit.spring.ai.practice;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import dev.armanruhit.spring.ai.practice.knowledge.ProductKnowledge;


@SpringBootTest
@AutoConfigureMockMvc
@Import(TestAiConfig.class)
public class AssistantGroundingTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    StubChatModel model;

    @Autowired
    ProductKnowledge knowledge;

    @BeforeEach
    void reset() {
        model.prompts.clear();
        model.queued.clear();
    }

    @Test
    void toolCallLoopReturnsFinalAnswer() throws Exception {
        model.enqueue(AssistantMessage.builder().content("").toolCalls(List.of(new AssistantMessage.ToolCall("call-1", "function", "listProducts", "{}"))).build());

        model.enqueue("The catalogue has Keyboard and Mouse.");

        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat").header("X-User", "ada@example.com").contentType(MediaType.APPLICATION_JSON).content("""
            {"message":"What products do you have?", "sessionId":"tool-test"}
            """))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("The catalogue has Keyboard and Mouse."));

        assertThat(model.prompts).hasSize(2);
        assertThat(model.prompts.get(1).getInstructions().toString()).contains("Keyboard");
    }

    @Test
    void handbookIsIngestedAndSearchable() {
        List<Document> matches = knowledge.search("What is the return policy?", 4);
        assertThat(matches).isNotEmpty();
        assertThat(matches.getFirst().getText()).contains("30 days");
        assertThat(knowledge.search("quantum physics", 4)).isEmpty();
    }

    @Test
    void askUsesRetrievedContextAndReturnsSources() throws Exception {
        model.enqueue("Returns are accepted within 30 days of delivery.");

        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask").header("X-User", "ada@example.com").contentType(MediaType.APPLICATION_JSON).content("""
                    {"question":"What is the return policy?"}
                    """))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("Returns are accepted within 30 days of delivery."))
                    .andExpect(MockMvcResultMatchers.jsonPath("$.answer").isNotEmpty())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.sources").isNotEmpty())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.sources[0]").value("product-handbook.txt#returns"));

        
        assertThat(model.prompts.getLast().getInstructions().toString()).contains("30 days of delivery.");
    }

    @Test
    void askWithNoMatchingDocumentReturnsNoSources() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask").header("X-User", "ada@example.com").contentType(MediaType.APPLICATION_JSON).content("""
            {"question":"quantum physics"}
        """)).andExpect(MockMvcResultMatchers.jsonPath("$.sources").isEmpty());
    }

    @Test
    void askRequiresCallerLabel() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask")
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"question":"What is the return policy?"}
        """))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void toolArgumentsArePassedToFindProducts() throws Exception {
        model.enqueue(AssistantMessage.builder().content("").toolCalls(List.of(new AssistantMessage.ToolCall(
            "call-2", "function", "findProducts", "{\"query\":\"Mouse\"}"
        ))).build());

        model.enqueue("Mouse is available.");

        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat").header("X-User", "ada@example.com").contentType(MediaType.APPLICATION_JSON).content("""
            {"message":"Find Mouse","sessionId":"tool-arg-test"}
        """))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("Mouse is available."));

        assertThat(model.prompts).hasSize(2);
        assertThat(model.prompts.get(1).getInstructions().toString()).contains("Mouse (2500 cents)")
        .doesNotContain("Keyboard");
    }
}
