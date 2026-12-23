package dev.armanruhit.spring.ai.practice.assistant;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Component;

@Component
class UsageRecorder {
    
    private final AtomicLong totalTokens = new AtomicLong();

    void record(Usage usage) {
        if (usage == null) {
            return;
        }

        Integer total = usage.getTotalTokens();
        if (total != null) {
            totalTokens.addAndGet(total);
        }
    }

    long totalTokens() {
        return totalTokens.get();
    }
}
