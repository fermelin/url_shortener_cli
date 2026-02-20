package com.example.shortener;

import com.example.shortener.config.Config;
import com.example.shortener.service.LinkAccessException;
import com.example.shortener.service.LinkService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты сервиса.
 */
class LinkServiceTest {

    @Test
    void shouldBlockAfterClickLimitIsReached() {
        Config config = new Config() {
            @Override
            public Duration getLinkTtl() {
                return Duration.ofDays(1);
            }

            @Override
            public String getShortBase() {
                return "clck.ru";
            }
        };

        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        LinkService service = new LinkService(config, clock);

        String code = service.create("https://example.com", 1);

        assertEquals("https://example.com", service.resolveAndConsume(code));
        LinkAccessException ex = assertThrows(LinkAccessException.class, () -> service.resolveAndConsume(code));
        assertTrue(ex.getMessage().toLowerCase().contains("лимит"));
    }

    @Test
    void shouldExpireAndRemoveLinkWhenTtlIsExceeded() {
        Config config = new Config() {
            @Override
            public Duration getLinkTtl() {
                return Duration.ofSeconds(10);
            }

            @Override
            public String getShortBase() {
                return "clck.ru";
            }
        };

        Instant t0 = Instant.parse("2026-01-01T00:00:00Z");
        MutableClock clock = new MutableClock(t0);
        LinkService service = new LinkService(config, clock);

        String code = service.create("https://example.com", 10);

        clock.set(t0.plusSeconds(11)); // TTL истек
        LinkAccessException ex = assertThrows(LinkAccessException.class, () -> service.resolveAndConsume(code));
        assertTrue(ex.getMessage().toLowerCase().contains("срок"));
    }

    @Test
    void shouldExtractCodeFromShortLink() {
        Config config = new Config() {
            @Override
            public Duration getLinkTtl() {
                return Duration.ofDays(1);
            }

            @Override
            public String getShortBase() {
                return "clck.ru";
            }
        };

        LinkService service = new LinkService(config, Clock.systemUTC());

        assertEquals("AbC123", service.extractCodeFromShortLink("https://clck.ru/AbC123"));
        assertEquals("AbC123", service.extractCodeFromShortLink("clck.ru/AbC123"));
    }

    @Test
    void shouldReturnExpiredCodesFromExpireAndGetCodes() {
        Config config = new Config() {
            @Override
            public Duration getLinkTtl() {
                return Duration.ofSeconds(1);
            }

            @Override
            public String getShortBase() {
                return "clck.ru";
            }
        };

        Instant t0 = Instant.parse("2026-01-01T00:00:00Z");
        MutableClock clock = new MutableClock(t0);
        LinkService service = new LinkService(config, clock);

        String code1 = service.create("https://example.com/1", 10);
        String code2 = service.create("https://example.com/2", 10);

        clock.set(t0.plusSeconds(2));
        List<String> expired = service.expireAndGetCodes();

        assertTrue(expired.contains(code1));
        assertTrue(expired.contains(code2));

        assertThrows(LinkAccessException.class, () -> service.resolveAndConsume(code1));
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        MutableClock(Instant instant) {
            this.instant = instant;
        }

        void set(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
