package dev.armanruhit.spring.ai.practice.catalog;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CatalogTools {
    private final CatalogService catalogService;
    
    @Tool(description = "List every product in the catalogue with its price in cents")
    public String listProducts() {
        return catalogService.products().stream()
                .map(product -> "%s (%d cents)".formatted(product.title(), product.priceCents()))
                .reduce("", (left, right) -> left.isEmpty() ? right : left + ";" + right);
    }

    @Tool(description = "Find products whose title contains the query")
    public String findProducts(@ToolParam(description = "Title text to match") String query) {
        return catalogService.search(query).stream().map(product -> "%s (%d cents)".formatted(product.title(), product.priceCents())).reduce("", (left, right) -> left.isEmpty() ? right : left + ";" + right);
    }
}
