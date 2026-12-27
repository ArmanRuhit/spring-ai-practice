package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.filter.Filter;

public class HandbookIndex {
    
    private static final Set<String> STOP_WORDS = Set.of("the", "and", "for", "with", "that", "this", "from", "what", "which", "how", "does", "can", "are", "need", "needs", "much", "when", "where", "why");

    private final Map<String, Document> chunks = new ConcurrentHashMap<>();

    void replace(List<Document> documents) {
        chunks.clear();
        documents.forEach(document -> chunks.put(document.getId(), document));
    }

    void clear() {
        chunks.clear();
    }

    void remove(String section) {
        chunks.values().removeIf(document -> section.equals(document.getMetadata().get("section")));
    }

    List<Document> search(String query, Filter.@Nullable Expression filter, int topK) {
        Set<String> queryTerms = terms(query);
        if (queryTerms.isEmpty()) {
            return List.of();
        }

        return chunks.values().stream()
                    .filter(document -> matches(document, filter))
                    .map(document -> new Scored(document, overlap(queryTerms, document.getText())))
                    .filter(scored -> scored.overlap > 0)
                    .sorted(Comparator.comparingInt(Scored::overlap).reversed())
                    .limit(topK)
                    .map(scored -> scored.document().mutate()
                            .score(scored.overlap() / (double) queryTerms.size())
                            .build())
                    .toList();
    }

    private record Scored(Document document, int overlap) {
    }

    private static boolean matches(Document document, Filter.@Nullable Expression filter) {
        if (filter == null) {
            return true;
        }

        return switch (filter.type()) {
            case AND -> matches(document, (Filter.Expression) filter.left())
                    && matches(document, (Filter.Expression) filter.right());
            case OR -> matches(document, (Filter.Expression) filter.left())
                    || matches(document, (Filter.Expression) filter.right());
            case EQ -> Objects.equals(
                    document.getMetadata().get(((Filter.Key) filter.left()).key()),
                    ((Filter.Value) filter.right()).value());
            default -> throw new IllegalArgumentException("Unsupported lexical filter: " + filter.type());
        };
    }

    private static Set<String> terms(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                .filter(term -> term.length() >= 3 && !STOP_WORDS.contains(term)).collect(Collectors.toSet());
    }

    private static int overlap(Set<String> queryTerms, String text) {
        Set<String> words = terms(text);

        return (int) queryTerms.stream().filter(words::contains).count();
    }
}
