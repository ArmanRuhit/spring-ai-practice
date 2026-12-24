package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductKnowledge {
    private final VectorStore vectorStore;

    public DocumentRetriever retriever() {
        return VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(4)
                .build();
    }

    public List<Document> search(String question, int topK) {
        return vectorStore
                .similaritySearch(SearchRequest.builder().query(question).topK(topK).similarityThreshold(0.5).build());
    }
}
