package dev.armanruhit.spring.ai.practice.knowledge;

import java.util.Locale;

public enum HandbookSection {
    RETURNS, WARRANTY, SHIPPING;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static HandbookSection from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
