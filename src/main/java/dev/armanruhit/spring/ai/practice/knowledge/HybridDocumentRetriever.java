package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.util.StringUtils;



public class HybridDocumentRetriever implements DocumentRetriever{

    

    private static final int RRF_K = 60;

    private final VectorStoreDocumentRetriever vectorRetriever;
    private final HandbookIndex lexicalIndex;
    private final int topK;

    public HybridDocumentRetriever(VectorStoreDocumentRetriever vectorRetriever, HandbookIndex lexicalIndex, int topK) {
        this.vectorRetriever = vectorRetriever;
        this.lexicalIndex = lexicalIndex;
        this.topK = topK;
    }

    @Override
    public List<Document> retrieve(Query query) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'retrieve'");
    }

    private Filter.@Nullable Expression filterFromQuery(Query query) {
        Object raw = query.context().get(VectorStoreDocumentRetriever.FILTER_EXPRESSION);

        if (raw instanceof Filter.Expression expression) {
            return expression;
        }

        if (raw instanceof String text && StringUtils.hasText(text)) {
            return new FilterExpressionTextParser().parse(text);
        }

        return null;
    }

    private List<Document> fuse(List<Document> vectorHits, List<Document> lexicalHits) {
        Map<String, Double> scores = new HashMap<>();
        Map<String, Document> documents = new LinkedHashMap<>();
        addRanks(vectorHits, scores, documents);
        addRanks(lexicalHits, scores, documents);

        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(topK)
                .map(entry -> documents.get(entry.getKey()).mutate().score(entry.getValue()).build()).toList();
    }

    private void addRanks(List<Document> hits, Map<String, Double> scores, Map<String, Document> documents) {
        for (int rank = 0; rank < hits.size(); rank++) {
            Document document = hits.get(rank);
            documents.putIfAbsent(document.getId(), document);
            scores.merge(document.getId(), 1.0 / (RRF_K + rank + 1), Double::sum);
        }
    }
    
}
