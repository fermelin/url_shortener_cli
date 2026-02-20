package com.example.shortener.domain;

import java.time.Instant;

/**
 * Сущность короткой ссылки, хранящаяся в памяти процесса.
 * При завершении приложения все данные пропадают.
 */
public final class Link {

    private final String originalUrl;
    private final int maxClicks;
    private final Instant createdAt;

    private int clicks;

    public Link(String originalUrl, int maxClicks, Instant createdAt) {
        this.originalUrl = originalUrl;
        this.maxClicks = maxClicks;
        this.createdAt = createdAt;
        this.clicks = 0;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getClicks() {
        return clicks;
    }

    /** Увеличивает счетчик переходов по ссылке. */
    public void incrementClicks() {
        clicks++;
    }

    /** Возвращает true, если лимит переходов исчерпан. */
    public boolean isClickLimitReached() {
        return clicks >= maxClicks;
    }
}
