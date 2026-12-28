package dev.armanruhit.spring.ai.practice.knowledge;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;

class HandbookIngestor {
    static final String SOURCE = "product-handbook.txt";
    static final int VERSION = 2;
    private static final int CHUNK_SIZE = 120;
    private static final int CHUNK_OVERLAP = 20;

    private final VectorStore vectorStore;
    private final Resource handbook;
    private final HandbookIndex index;

    HandbookIngestor(VectorStore vectorStore, HandbookIndex index, Resource handbook) {
        this.vectorStore = vectorStore;
        this.handbook = handbook;
        this.index = index;
    }

    int ingest() {
        List<Document> chunks = split(handbook);
        vectorStore.add(chunks);
        index.replace(chunks);
        return chunks.size();
    }

    List<Document> split(Resource resource) {
        List<Document> raw = new TextReader(resource).read();
        String text = raw.getFirst().getText();

        List<Document> sections = new ArrayList<>();
        String section = null;

        StringBuilder body = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            if (line.startsWith("# ")) {
                addSection(sections, section, body);
                section = line.substring(2).trim().toLowerCase(Locale.ROOT);
                body.setLength(0);
            } else if (section != null) {
                body.append(line).append('\n');
            }
        }

        addSection(sections, section, body);

        List<Document> chunks = TokenTextSplitter.builder().withChunkSize(CHUNK_SIZE).withChunkOverlap(CHUNK_OVERLAP)
                .withMinChunkSizeChars(120).build().apply(sections);

        Map<String, Integer> positions = new HashMap<>();
        List<Document> stamped = new ArrayList<>(chunks.size());
        for (Document chunk : chunks) {
            String sectionName = String.valueOf(chunk.getMetadata().get("section"));

            int position = positions.merge(sectionName, 1, Integer::sum) - 1;
            String id = UUID.nameUUIDFromBytes(
                    (SOURCE + ":" + sectionName + ":" + position + ":" + VERSION).getBytes(StandardCharsets.UTF_8))
                    .toString();

            stamped.add(chunk.mutate().id(id).metadata("chunk", position).metadata("version", VERSION).build());
        }

        return stamped;
    }

    private static void addSection(List<Document> sections, String section, StringBuilder body) {
        if (section == null || body.toString().isBlank()) {
            return;
        }

        sections.add(Document.builder().text(body.toString().trim()).metadata("source", SOURCE)
                .metadata("section", section).metadata("version", VERSION).build());
    }
}
