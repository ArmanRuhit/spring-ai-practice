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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestAiConfig.class)
class AssistantTest {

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
    void assistantAnswers() throws Exception {
        model.enqueue("Keyboard and Mouse are in stock.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                .header("X-User", "ada@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {"message":"What is in the catalogue?"}
                        """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("Keyboard and Mouse are in stock."));

        assertThat(model.prompts.getFirst().getInstructions().toString()).contains("ada@example.com");
    }

    @Test
    void blankMessageIsRejected() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                .header("X-User", "ada@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"message":""}
                        """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void missingCallerLabelIsRejected() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat").content("""
                {"message":"Hello"}
                """)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    
}
