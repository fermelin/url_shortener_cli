package com.example.shortener;

import com.example.shortener.util.UrlValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit-тесты валидации URL.
 */
class UrlValidatorTest {

    @Test
    void shouldAcceptValidHttpUrls() {
        assertDoesNotThrow(() -> UrlValidator.validateForShortening("http://example.com/path"));
        assertDoesNotThrow(() -> UrlValidator.validateForShortening("https://example.com"));
    }

    @Test
    void shouldRejectInvalidUrls() {
        assertThrows(IllegalArgumentException.class, () -> UrlValidator.validateForShortening("not a url"));
        assertThrows(IllegalArgumentException.class, () -> UrlValidator.validateForShortening("/relative/path"));
        assertThrows(IllegalArgumentException.class, () -> UrlValidator.validateForShortening("ftp://example.com"));
        assertThrows(IllegalArgumentException.class, () -> UrlValidator.validateForShortening("https:///nohost"));
    }
}
