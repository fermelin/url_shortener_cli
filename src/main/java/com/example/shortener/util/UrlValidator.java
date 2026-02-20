package com.example.shortener.util;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Валидация URL, который пользователь хочет сократить.
 */
public final class UrlValidator {

    private UrlValidator() {
    }

    /**
     * Проверяет, что URL:
     * - корректно парсится
     * - абсолютный
     * - имеет схему http/https
     * - содержит host
     *
     * @throws IllegalArgumentException если URL невалидный
     */
    public static void validateForShortening(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL не должен быть пустым");
        }

        URI uri;
        try {
            uri = new URI(url.trim());
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некорректный URL: " + url);
        }

        if (!uri.isAbsolute()) {
            throw new IllegalArgumentException("URL должен быть абсолютным (например, https://example.com/)");
        }

        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Поддерживаются только схемы http и https");
        }

        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("URL должен содержать домен (host)");
        }
    }
}
