package dev.armanruhit.spring.ai.practice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestAiConfig.class)
class AssistantProductionRagTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    StubChatModel model;

    @BeforeEach
    void reset() {
        model.prompts.clear();
        model.queued.clear();
    }

    @Test
    void sectionFilterScopesRetrieval() throws Exception {
        model.enqueue("Shipping is free over 5000 cents.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask")
                .header("X-User", "filter@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question":"When does the parcel dispatch?","section":"shipping"}
                        """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.sources[0]").value("product-handbook.txt#shipping"));

        assertThat(model.prompts.getLast().getInstructions().toString()).contains("5000 cents");

        model.enqueue("I do not know.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask")
                .header("X-User", "filter@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question":"When does the parcel dispatch?","section":"returns"}
                        """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.sources").isEmpty());
    }


    @Test
    void invalidSectionIsRejected() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask")
                .header("X-User", "filter@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question":"When does the parcel dispatch?","section":"pricing"}
                        """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void hybridRetrievalFindsLexicalMatch() throws Exception {
        model.enqueue("Warranty claims need the order number.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/ask")
                .header("X-User", "hybrid@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"question":"Which order number is required?"}
                """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("Warranty claims need the order number."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.sources").isNotEmpty());

        assertThat(model.prompts.getLast().getInstructions().toString()).contains("order number");
    }
    
}
