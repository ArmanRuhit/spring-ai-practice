package dev.armanruhit.spring.ai.practice.catalog;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;

@Service
public class CatalogService {
    private final List<Product> products = new CopyOnWriteArrayList<>(List.of(
        new Product(1L, "Keyboard", 4900),
        new Product(2L, "Mouse", 2500)
    ));

    public List<Product> products() {
        return List.copyOf(products);
    }

    public String describeAll() {
        return products.stream()
                    .map(product -> "%s (%d cents)".formatted(product.title(), product.priceCents()))
                    .reduce("", (left, right) -> left.isEmpty() ? right : left + ";" + right);
    }

    public List<Product> search(String query) {
        String needle = query == null ? "" : query.toLowerCase();

        return products.stream()
                .filter(product -> product.title().toLowerCase().contains(needle))
                .toList();
    }
}
