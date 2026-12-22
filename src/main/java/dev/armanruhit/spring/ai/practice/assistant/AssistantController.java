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
    record ChatRequest(@NotBlank String message) {
    }

    /**
     * ChatResponse
     */
    record ChatResponse(String answer) {
    }

    private final AssistantService assistantService;

    @PostMapping("/assistant/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, @RequestHeader("X-User") String username) {
        return new ChatResponse(assistantService.chat(request.message(), username));
    }
    
}
