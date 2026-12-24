package dev.armanruhit.spring.ai.practice;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.metadata.FinishReasonCategory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

import reactor.core.publisher.Flux;

public class StubChatModel implements ChatModel {

    public final List<Prompt> prompts = new CopyOnWriteArrayList<>();
    public final Queue<ChatResponse> queued = new ConcurrentLinkedQueue<>();
    
    public void enqueue(String text) {
        queued.add(new ChatResponse(List.of(new Generation(new AssistantMessage(text),
                ChatGenerationMetadata.builder().finishReason("stop").build()))));
    }

    public void enqueue(AssistantMessage message) {
        queued.add(response(message));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(call(prompt));
    }

    private ChatResponse response(AssistantMessage message) {
        
        ChatGenerationMetadata generationMetadata = message.hasToolCalls() ? ChatGenerationMetadata.builder().finishReason("tool_calls").finishReasonCategory(FinishReasonCategory.TOOL_CALL).build() : ChatGenerationMetadata.builder().finishReason("stop").build();
        
        return new ChatResponse(
            List.of(new Generation(message, generationMetadata)),
            ChatResponseMetadata.builder()
                .id("stub")
                .model("stub-model")
                .usage(new DefaultUsage(10, 5))
                .build()
        );
    }

    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        ChatResponse next = queued.poll();
        return next != null ? next : response(new AssistantMessage("stub answer"));
    }

}
