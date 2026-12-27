package dev.armanruhit.spring.ai.practice.assistant;

import dev.armanruhit.spring.ai.practice.catalog.CatalogTools;
import dev.armanruhit.spring.ai.practice.knowledge.HandbookSection;
import dev.armanruhit.spring.ai.practice.knowledge.ProductKnowledge;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import dev.armanruhit.spring.ai.practice.catalog.CatalogService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
class AssistantService {
    
    private final ProductKnowledge productKnowledge;
    private final CatalogTools catalogTools;
    private final ChatClient assistantChatClient;
    private final ChatClient statelessChatClient;
    private final CatalogService catalogService;
    private final RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;


    String chat(String message, String sessionKey, String username) {
        return assistantChatClient.prompt()
                    .user(message)
                    .system(system -> system.param("username", username))
                    .tools(catalogTools)
                    .advisors(SessionAdvisors.session(sessionKey))
                    .call()
                    .content();
    }

    ProductDraft draft(String brief, String username) {
        String catalogue = catalogService.describeAll();

        return statelessChatClient.prompt()
                    .system(system -> system.param("username", username)).user(user -> user.text("""
                        Draft one product for this brief: {brief}
                        Existing catalogue: {catalogue}
                        Return a title, a short description a price in cents, and 2 to 4 tags.
                    """).param("brief", brief).param("catalogue", catalogue))
                    .call()
                    .entity(ProductDraft.class, spec -> spec.validateSchema());
    }

    Flux<String> stream(String message, String sessionKey, String username) {
        return assistantChatClient.prompt()
                    .user(message)
                    .system(system -> system.param(("username"), username))
                    .advisors(SessionAdvisors.session(sessionKey))
                    .stream()
                    .content();
    }

    record AskResult(String answer, List<String> sources) {}

    AskResult ask(String question, String username) {

        ChatResponse response = statelessChatClient.prompt()
                    .system(system -> system.param("username", username))
                    .advisors(retrievalAugmentationAdvisor)
                    .user(question)
                    .call()
                    .chatResponse();

        List<Document> documents = response.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT);

        List<String> sources = documents == null ? List.of() : documents.stream().map(document -> String.valueOf(document.getMetadata().getOrDefault("source", "product-handbook"))).distinct().toList();

        return new AskResult(response.getResult().getOutput().getText(), sources);
    }


    AskResult ask(String question, String username, HandbookSection section) {
        var request = statelessChatClient.prompt().system(system -> system.param("username", username)).advisors(retrievalAugmentationAdvisor).user(question);

        if(section != null) {
            request = request.advisors(a -> a.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, productKnowledge.sectionFilter(section)));
        }

        ChatResponse response = request.call().chatResponse();
        List<Document> documents = response.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT);

        List<String> sources = documents == null ? List.of() : documents.stream().map(AssistantService::sourceLabel).distinct().toList();

        return new AskResult(response.getResult().getOutput().getText(), sources);
    }


    private static String sourceLabel(Document document) {
        String source = String.valueOf(document.getMetadata().getOrDefault("source", "product-handbook"));

        Object section = document.getMetadata().get("section");
        return section == null ? source : source + "#" + section;
    }
}
