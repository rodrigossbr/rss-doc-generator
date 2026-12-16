package br.com.rss.docgenerator.config.cache;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class BoundedTtlCacheTest {

    @Test
    void shouldExpireEntriesAfterTtlAndEvictLeastRecentlyUsedWhenOverCapacity() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-16T12:00:00Z"));
        BoundedTtlCache cache = new BoundedTtlCache("test", 2, Duration.ofSeconds(30), clock);

        cache.put("a", "val-a");
        cache.put("b", "val-b");
        assertThat(cache.get("a", String.class)).isEqualTo("val-a");

        // 'a' foi acessado recentemente, então 'b' deve ser removido ao inserir 'c'
        cache.put("c", "val-c");
        assertThat(cache.get("b", String.class)).isNull();
        assertThat(cache.get("a", String.class)).isEqualTo("val-a");
        assertThat(cache.get("c", String.class)).isEqualTo("val-c");

        clock.advance(Duration.ofSeconds(31));
        assertThat(cache.get("a", String.class)).isNull();
        assertThat(cache.get("c", String.class)).isNull();
    }

    private static final class MutableClock extends Clock {

        private final AtomicReference<Instant> current;

        private MutableClock(Instant initial) {
            this.current = new AtomicReference<>(initial);
        }

        void advance(Duration duration) {
            current.updateAndGet(now -> now.plus(duration));
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current.get();
        }
    }
}
