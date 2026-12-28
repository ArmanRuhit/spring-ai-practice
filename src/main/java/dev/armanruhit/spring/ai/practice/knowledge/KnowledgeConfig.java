package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;


@Configuration(proxyBeanMethods = false)
class KnowledgeConfig {
    
    // private final ApplicationRunner ingestHandBook;


    // KnowledgeConfig(ApplicationRunner ingestHandBook) {
    //     this.ingestHandBook = ingestHandBook;
    // }

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    HandbookIndex handbookIndex() {
        return new HandbookIndex();
    }

    @Bean
    HandbookIngestor handbookIngestor(VectorStore vectorStore, HandbookIndex index, @Value("classpath:product-handbook.txt") Resource handbook) {
        return new HandbookIngestor(vectorStore, index, handbook);
    }
    

    // @Bean
    // ApplicationRunner ingestHandBook(VectorStore vectorStore, @Value("classpath:product-handbook.txt") Resource handbook) {
    //     return args -> {
    //         List<Document> documents = new TextReader(handbook).read();

    //         List<Document> chunks = TokenTextSplitter.builder().withChunkSize(300).withChunkOverlap(40).build().apply(documents);

    //         vectorStore.add(chunks);
    //     };
    // }


        @Bean
    ApplicationRunner ingestHandBook(HandbookIngestor handbookIngestor) {
        return args -> {
            handbookIngestor.ingest();
        };
    }
}
