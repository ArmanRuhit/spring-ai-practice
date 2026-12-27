package dev.armanruhit.spring.ai.practice;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

public class StubEmbeddingModel implements EmbeddingModel {

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> results = request.getInstructions().stream().map(text -> new Embedding(vector(text), 0))
                .toList();

        return new EmbeddingResponse(results);
    }

    // private float[] vector(String text) {
    // String lower = text == null ? "" : text.toLowerCase();
    // if (lower.contains("return")) {
    // return new float[]{ 1f, 0f, 0f };
    // }

    // if (lower.contains("ship") || lower.contains("delivery")) {
    // return new float[] { 0f, 1f, 0f};
    // }

    // return new float[] { 0f, 0f, 1f };
    // }

    private float[] vector(String text) {
        String lower = text == null ? "" : text.toLowerCase();
        if (lower.contains("return") || lower.contains("refund")) {
            return new float[] { 1f, 0f, 0f, 0f };
        }
        if (lower.contains("ship") || lower.contains("delivery")
                || lower.contains("parcel") || lower.contains("dispatch")) {
            return new float[] { 0f, 1f, 0f, 0f };
        }
        if (lower.contains("warranty") || lower.contains("claim") || lower.contains("repair")) {
            return new float[] { 0f, 0f, 1f, 0f };
        }
        return new float[] { 0f, 0f, 0f, 1f };
    }

    @Override
    public float[] embed(Document document) {
        return vector(document.getText());
    }

}
