package com.example.shortener;

import com.example.shortener.domain.Link;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-тесты сущности Link.
 */
class LinkTest {

    @Test
    void shouldReachClickLimitAfterExpectedNumberOfClicks() {
        Link link = new Link("https://example.com", 2, Instant.EPOCH);

        assertFalse(link.isClickLimitReached());
        link.incrementClicks();
        assertFalse(link.isClickLimitReached());
        link.incrementClicks();
        assertTrue(link.isClickLimitReached());
    }
}
