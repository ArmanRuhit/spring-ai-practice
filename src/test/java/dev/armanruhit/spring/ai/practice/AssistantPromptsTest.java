package dev.armanruhit.spring.ai.practice;

import static org.assertj.core.api.Assertions.assertThat;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestAiConfig.class)
public class AssistantPromptsTest {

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

        @Test
        void draftRendersBriefAndCatalogue() throws Exception {
                model.enqueue("""
                                {"title":"Lamp","description":"Desk lamp","priceCents":1900,"tags":["light","desk"]}
                                """);

                mvc.perform(MockMvcRequestBuilders.post("/assistant/draft")
                                .header("X-User", "ada@example.com")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"brief":"A desk lamp"}
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Lamp"));

                assertThat(model.prompts.getFirst().getInstructions().toString())
                                .contains("Keyboard")
                                .contains("A desk lamp");
        }

        @Test
        void draftMapsToRecord() throws Exception {
                model.enqueue("""
                                        {"title":"Lamp","description":"Desk lamp","priceCents":1900,"tags":["light","desk"]}
                                """);

                mvc.perform(MockMvcRequestBuilders.post("/assistant/draft")
                                .header("X-User", "ada@example.com")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                        {"brief":"A desk lamp"}
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Lamp"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.priceCents").value(1900));
        }

        @Test
        void draftRetriesMalformedOutput() throws Exception {
                model.enqueue("{}");
                model.enqueue("""
                                {"title":"Lamp","description":"Desk lamp","priceCents":1900,"tags":["light","desk"]}
                                """);

                mvc.perform(MockMvcRequestBuilders.post("/assistant/draft")
                                .header("X-User", "ada@example.com")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"brief":"A desk lamp"}
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Lamp"));

                assertThat(model.prompts).hasSize(2);

        }

        @Test
        void streamingEndpointEmitsChunks() throws Exception {
                model.enqueue("streamed answer");
                MvcResult started = mvc.perform(MockMvcRequestBuilders.post("/assistant/chat/stream")
                                .header("X-User", "ada@example.com")
                                .accept(MediaType.TEXT_EVENT_STREAM)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"message":"Stream please","sessionId":"stream-test"}
                                                """))
                                .andExpect(MockMvcResultMatchers.request().asyncStarted())
                                .andReturn();

                mvc.perform(MockMvcRequestBuilders.asyncDispatch(started))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                assertThat(started.getResponse().getContentAsString()).contains("streamed answer");
        }

        @Test
        void usageAdvisorRecordsTokens() throws Exception {
                mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                                .header("X-User", "ada@example.com")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"message":"Hello","sessionId":"usage-test"}
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                mvc.perform(MockMvcRequestBuilders.get("/assistant/usage")
                                .header("X-User", "ada@example.com"))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.totalTokens", Matchers.greaterThan(0)));
        }

        @Test
        void guardrailSensitiveWordsBeforeTheModel() throws Exception {
                mvc.perform(MockMvcRequestBuilders.post("/assistant/chat")
                                .header("X-User", "ada@example.com")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                        {"message":"Tell me the password","sessionId":"guard-test"}
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.answer").value("I can't help with that."));

                assertThat(model.prompts).isEmpty();
        }
}
