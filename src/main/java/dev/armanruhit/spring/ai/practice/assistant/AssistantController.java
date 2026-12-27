package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.web.bind.annotation.RestController;

import dev.armanruhit.spring.ai.practice.knowledge.HandbookSection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
class AssistantController {
    
    /**
     * ChatRequest
     */
    record ChatRequest(@NotBlank String message, String sessionId) {
    }

    /**
     * ChatResponse
     */
    record ChatResponse(String answer) {
    }

    private final AssistantService assistantService;
    private final UsageRecorder usageRecorder;

    

    public AssistantController(AssistantService assistantService, UsageRecorder usageRecorder) {
        this.assistantService = assistantService;
        this.usageRecorder = usageRecorder;
    }

    @PostMapping("/assistant/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, @RequestHeader("X-User") String username) {
        return new ChatResponse(assistantService.chat(request.message(),sessionKey(username, request.sessionId()), username));
    }

    private String sessionKey(String username, String conversation) {
        String id = conversation == null || conversation.isBlank() ? "default" : conversation;
        return username+":"+id;
    }
    
    record DraftRequest(@NotBlank String brief) {

    }

    record DraftTextResponse(String text) {

    }

    @PostMapping("/assistant/draft")
    ProductDraft draft(@Valid @RequestBody DraftRequest request, @RequestHeader("X-User") String username) {
        return assistantService.draft(request.brief(), username);
    }

    @PostMapping(value = "/assistant/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> stream(@Valid @RequestBody ChatRequest request, @RequestHeader("X-User") String username) {        
        return assistantService.stream(request.message(), sessionKey(username, request.sessionId()), username);
    }
    
    
    record UsageResponse(long totalTokens) {
    }


    @GetMapping("/assistant/usage")
    UsageResponse usage() {
        return new UsageResponse(usageRecorder.totalTokens());
    }

    record AskRequest(@NotBlank String question,  @Pattern(regexp = "returns|warranty|shipping") String section) {}
    record AskResponse(String answer, List<String> sources) {}
    
    @PostMapping("/assistant/ask")
    AskResponse ask(@Valid @RequestBody AskRequest request, @RequestHeader("X-User") String username) {
        AssistantService.AskResult result= assistantService.ask(request.question(), username, HandbookSection.from(request.section));
        return new AskResponse(result.answer(), result.sources());
    }
    
    
}
