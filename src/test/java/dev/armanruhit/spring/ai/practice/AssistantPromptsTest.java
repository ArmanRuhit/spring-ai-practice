package dev.armanruhit.spring.ai.practice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

public class AssistantPromptsTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    StubChatModel model;

    @Test
    void sessionRemembersAndIsScopedByUser() throws Exception {
        model.enqueue("Noted.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                .header("X-User", "ada@example.com")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"message":"My name is Ada.", "sessionId":"memory-test"}
                        """)).andExpect(MockMvcResultMatchers.status().isOk());

        model.enqueue("You are Ada.");
        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat").header("X-User", "ada@example.com")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"message":"What is my name?", "sessionId":"memory-test"}
                        """)).andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("You are Ada."));

        assertThat(model.prompts.get(1).getInstructions().toString())
                .contains("My name is Ada.");

        mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                .header("X-User", "admin@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"message":"What is my name?","sessionId":"memory-test"}
                        """))
                .andExpect(MockMvcResultMatchers.status().isOk());

        assertThat(model.prompts.get(2).getInstructions().toString())
                .doesNotContain("My name is Ada.");
    }
}
