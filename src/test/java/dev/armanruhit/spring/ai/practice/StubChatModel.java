package dev.armanruhit.spring.ai.practice;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

public class StubChatModel implements ChatModel {

    public final List<Prompt> prompts = new CopyOnWriteArrayList<>();
    public final Queue<ChatResponse> queued = new ConcurrentLinkedQueue<>();

    public void enqueue(String text) {
        queued.add(new ChatResponse(List.of(new Generation(new AssistantMessage(text),
                ChatGenerationMetadata.builder().finishReason("stop").build()))));
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        ChatResponse next = queued.poll();

        if (next != null) {
            return next;
        }

        return new ChatResponse(List.of(new Generation(new AssistantMessage("stub answer"))));
    }

}
