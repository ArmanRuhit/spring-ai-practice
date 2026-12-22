package dev.armanruhit.spring.ai.practice.catalog;


public record Product(
    long id,
    String title,
    int priceCents
) {
}
