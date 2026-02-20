package com.example.shortener.config;

import java.time.Duration;

/**
 * Интерфейс конфигурации приложения.
 * Нужен, чтобы проще тестировать сервис без чтения файлов.
 */
public interface Config {

    /**
     * Время жизни ссылки (TTL).
     */
    Duration getLinkTtl();

    /**
     * Базовый домен короткой ссылки (без схемы).
     */
    String getShortBase();
}
