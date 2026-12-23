package dev.armanruhit.spring.ai.practice.assistant;

import java.util.List;

record ProductDraft(
    String title,
    String description,
    int priceCents,
    List<String> tags
) {
    
}
