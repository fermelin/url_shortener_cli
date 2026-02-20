package com.example.shortener.service;

import com.example.shortener.config.Config;
import com.example.shortener.domain.Link;
import com.example.shortener.util.ShortCodeGenerator;
import com.example.shortener.util.UrlValidator;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис сокращения ссылок.
 * Хранит данные в памяти (Map), при завершении приложения все ссылки исчезают.
 */
public final class LinkService {

    private final Map<String, Link> storage = new HashMap<>();
    private final Config config;
    private final Clock clock;

    public LinkService(Config config) {
        this(config, Clock.systemUTC());
    }

    public LinkService(Config config, Clock clock) {
        this.config = config;
        this.clock = clock;
    }

    /**
     * Создает короткую ссылку с лимитом переходов.
     */
    public String create(String url, int limit) {
        UrlValidator.validateForShortening(url);

        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит переходов должен быть положительным");
        }

        for (int i = 0; i < 10; i++) {
            String code = ShortCodeGenerator.generate(6);
            if (!storage.containsKey(code)) {
                storage.put(code, new Link(url.trim(), limit, Instant.now(clock)));
                return code;
            }
        }
        throw new IllegalStateException("Не удалось сгенерировать уникальный код");
    }

    /**
     * Возвращает отображаемую короткую ссылку (например, https://clck.ru/AbC123).
     */
    public String formatShortLink(String code) {
        return "https://" + config.getShortBase() + "/" + code;
    }

    /**
     * Открывает ссылку в браузере по введенной пользователем короткой ссылке.
     */
    public void openByShortLink(String shortLink) throws IOException {
        String code = extractCodeFromShortLink(shortLink);
        String url = resolveAndConsume(code);
        Desktop.getDesktop().browse(URI.create(url));
    }

    /**
     * Переводит код в оригинальный URL и увеличивает счетчик переходов.
     */
    public String resolveAndConsume(String code) {
        if (code == null || code.isBlank()) {
            throw new LinkAccessException("Пустой код ссылки");
        }

        Link link = storage.get(code);
        if (link == null) {
            throw new LinkAccessException("Ссылка не найдена");
        }

        if (isExpired(link)) {
            storage.remove(code);
            throw new LinkAccessException("Срок действия ссылки истек");
        }

        if (link.isClickLimitReached()) {
            throw new LinkAccessException("Лимит переходов исчерпан");
        }

        link.incrementClicks();
        return link.getOriginalUrl();
    }

    /**
     * Удаляет из хранилища все "протухшие" ссылки и возвращает список кодов,
     * по которым TTL истек.
     */
    public List<String> expireAndGetCodes() {
        List<String> expiredCodes = new ArrayList<>();
        List<String> toRemove = new ArrayList<>();

        for (Map.Entry<String, Link> e : storage.entrySet()) {
            if (isExpired(e.getValue())) {
                expiredCodes.add(e.getKey());
                toRemove.add(e.getKey());
            }
        }

        for (String code : toRemove) {
            storage.remove(code);
        }

        return expiredCodes;
    }

    /**
     * Достает код из короткой ссылки (с схемой или без).
     */
    public String extractCodeFromShortLink(String shortLink) {
        if (shortLink == null || shortLink.isBlank()) {
            throw new LinkAccessException("Короткая ссылка не должна быть пустой");
        }

        String raw = shortLink.trim();
        String normalized = raw.contains("://") ? raw : "https://" + raw;

        URI uri;
        try {
            uri = URI.create(normalized);
        } catch (IllegalArgumentException e) {
            throw new LinkAccessException("Некорректная короткая ссылка: " + shortLink);
        }

        String host = uri.getHost();
        if (host == null || !host.equalsIgnoreCase(config.getShortBase())) {
            throw new LinkAccessException("Короткая ссылка должна быть на домене " + config.getShortBase());
        }

        String path = uri.getPath();
        if (path == null || path.isBlank() || path.equals("/")) {
            throw new LinkAccessException("В короткой ссылке отсутствует код");
        }

        String code = path.startsWith("/") ? path.substring(1) : path;
        int slash = code.indexOf('/');
        if (slash >= 0) {
            code = code.substring(0, slash);
        }

        if (code.isBlank()) {
            throw new LinkAccessException("В короткой ссылке отсутствует код");
        }
        return code;
    }

    private boolean isExpired(Link link) {
        Instant now = Instant.now(clock);
        return link.getCreatedAt().plus(config.getLinkTtl()).isBefore(now);
    }
}
