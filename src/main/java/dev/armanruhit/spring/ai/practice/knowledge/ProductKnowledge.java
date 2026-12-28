package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductKnowledge {
    private final VectorStore vectorStore;
    private final HandbookIndex index;

    public DocumentRetriever retriever() {
        VectorStoreDocumentRetriever vectorRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(6)
                .build();

        return new HybridDocumentRetriever(vectorRetriever, index, 4);
    }

    public List<Document> search(String question, int topK) {
        return vectorStore
                .similaritySearch(SearchRequest.builder().query(question).topK(topK).similarityThreshold(0.5).build());
    }

    public List<Document> search(String question, int topK, HandbookSection section) {
        return vectorStore.similaritySearch(SearchRequest.builder().query(question).topK(topK).similarityThreshold(0.5)
                .filterExpression(sectionFilter(section))
                .build());
    }

    public Filter.Expression sectionFilter(HandbookSection section) {
        return new FilterExpressionBuilder().eq("section", section.id()).build();
    }
}
