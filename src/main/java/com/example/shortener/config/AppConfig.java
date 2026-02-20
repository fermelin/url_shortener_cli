package com.example.shortener.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Конфигурация приложения.
 * Читается из файла application.properties, который должен лежать рядом с jar.
 * <p>
 * ВАЖНО:
 * - Если нужных свойств нет — приложение завершается с ошибкой.
 */
public final class AppConfig implements Config {

    public static final String FILE_NAME = "application.properties";

    public static final String KEY_TTL_MILLIS = "link.ttl.millis";
    public static final String KEY_SHORT_BASE = "short.base";

    private final Duration linkTtl;
    private final String shortBase;

    /**
     * Загружает конфигурацию из файла ./application.properties.
     */
    public AppConfig() throws IOException {
        this(Path.of(FILE_NAME));
    }

    /**
     * Загружает конфигурацию из указанного файла.
     */
    public AppConfig(Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalStateException("Файл конфигурации не найден: " + file.toAbsolutePath() + ". Положите " + FILE_NAME + " рядом с приложением.");
        }

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(file.toFile())) {
            props.load(fis);
        }

        this.linkTtl = Duration.ofMillis(readRequiredLong(props, KEY_TTL_MILLIS));
        this.shortBase = readRequiredNonBlank(props, KEY_SHORT_BASE);
    }

    /**
     * Читает обязательное строковое свойство, которое не должно быть пустым.
     */
    private static String readRequiredNonBlank(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("В конфигурации отсутствует обязательное свойство: " + key);
        }
        return value.trim();
    }

    /**
     * Читает обязательное числовое свойство типа long.
     */
    private static long readRequiredLong(Properties props, String key) {
        String raw = readRequiredNonBlank(props, key);
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Свойство " + key + " должно быть числом long, но было: " + raw);
        }
    }

    @Override
    public Duration getLinkTtl() {
        return linkTtl;
    }

    @Override
    public String getShortBase() {
        return shortBase;
    }
}
