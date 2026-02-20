package com.example.shortener;

import com.example.shortener.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты чтения и валидации application.properties.
 */
class AppConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldFailWhenConfigFileIsMissing() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                                                () -> new AppConfig(tempDir.resolve("missing.properties")));
        assertTrue(ex.getMessage().toLowerCase().contains("не найден"));
    }

    @Test
    void shouldFailWhenRequiredPropertiesAreMissing() throws Exception {
        Path file = tempDir.resolve("application.properties");
        Files.writeString(file, "link.ttl.millis=1000\n", java.nio.charset.StandardCharsets.UTF_8);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> new AppConfig(file));
        assertTrue(ex.getMessage().contains(AppConfig.KEY_SHORT_BASE));
    }

    @Test
    void shouldReadAllRequiredProperties() throws Exception {
        Path file = tempDir.resolve("application.properties");
        Files.writeString(file, "link.ttl.millis=1000\nshort.base=clck.ru\n", java.nio.charset.StandardCharsets.UTF_8);

        AppConfig cfg = new AppConfig(file);
        assertEquals(1000, cfg.getLinkTtl().toMillis());
        assertEquals("clck.ru", cfg.getShortBase());
    }
}
