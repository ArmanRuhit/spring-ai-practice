package dev.armanruhit.spring.ai.practice.assistant;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.core.Ordered;

class TokenUsageAdvisor implements BaseAdvisor{

    private final UsageRecorder usageRecorder;

    public TokenUsageAdvisor(UsageRecorder usageRecorder) {
        this.usageRecorder = usageRecorder;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1000;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        if (chatClientResponse.chatResponse() != null) {
            usageRecorder.record(chatClientResponse.chatResponse().getMetadata().getUsage());
        }

        return chatClientResponse;
    }
    
}
