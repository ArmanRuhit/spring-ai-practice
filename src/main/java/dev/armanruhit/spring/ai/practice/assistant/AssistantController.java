package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@RestController
@RequiredArgsConstructor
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
    DraftTextResponse draft(@Valid @RequestBody DraftRequest request, @RequestHeader("X-User") String username) {
        
        return new DraftTextResponse(assistantService.draft(request.brief(), username));
    }
    
}
