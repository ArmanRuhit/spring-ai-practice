package dev.armanruhit.spring.ai.practice.knowledge;


import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.core.io.ByteArrayResource;

import dev.armanruhit.spring.ai.practice.StubEmbeddingModel;

class HandbookIngestorTest {
    @Test
    void chunkPolicyBoundsTokensAndPreservesMetadata() {
        SimpleVectorStore store = SimpleVectorStore.builder(new StubEmbeddingModel()).build();

        String text = "# Returns\n" + "Products can be returned within 30 days. ".repeat(80);

        HandbookIndex index = new HandbookIndex();

        HandbookIngestor ingestor = new HandbookIngestor(store, index, new ByteArrayResource(text.getBytes(StandardCharsets.UTF_8)));

        List<Document> chunks = ingestor.split(new ByteArrayResource(text.getBytes(StandardCharsets.UTF_8)));
        JTokkitTokenCountEstimator tokens = new JTokkitTokenCountEstimator();

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> {
            assertThat(chunk.getMetadata()).containsEntry("source", "product-handbook.txt");

            assertThat(chunk.getMetadata()).containsEntry("section", "returns");
            assertThat(tokens.estimate(chunk.getText())).isLessThanOrEqualTo(120);
        });
    }
}
