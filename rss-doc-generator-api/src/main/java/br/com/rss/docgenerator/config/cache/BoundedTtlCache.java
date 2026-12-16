package br.com.rss.docgenerator.config.cache;

import java.time.Clock;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleValueWrapper;

/**
 * Cache em memória thread-safe com limite máximo de entradas (LRU) e expiração por TTL.
 */
public class BoundedTtlCache implements Cache {

    private final String name;
    private final long ttlMillis;
    private final Clock clock;
    private final Map<Object, CacheEntry> store;

    public BoundedTtlCache(String name, int maxSize, Duration ttl) {
        this(name, maxSize, ttl, Clock.systemUTC());
    }

    BoundedTtlCache(String name, int maxSize, Duration ttl, Clock clock) {
        this.name = name;
        this.ttlMillis = Math.max(1L, ttl.toMillis());
        this.clock = clock;
        int capacity = Math.max(1, maxSize);
        this.store = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Object, CacheEntry> eldest) {
                return size() > capacity;
            }
        });
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getNativeCache() {
        return store;
    }

    @Override
    public @Nullable ValueWrapper get(Object key) {
        CacheEntry entry = store.get(key);
        if (entry == null) {
            return null;
        }
        if (isExpired(entry)) {
            store.remove(key, entry);
            return null;
        }
        return new SimpleValueWrapper(entry.value());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(Object key, @Nullable Class<T> type) {
        ValueWrapper wrapper = get(key);
        if (wrapper == null) {
            return null;
        }
        Object value = wrapper.get();
        if (value != null && type != null && !type.isInstance(value)) {
            throw new IllegalStateException(
                    "Valor em cache incompatível com o tipo esperado " + type.getName());
        }
        return (T) value;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(Object key, Callable<T> valueLoader) {
        ValueWrapper existing = get(key);
        if (existing != null) {
            return (T) existing.get();
        }
        synchronized (store) {
            ValueWrapper doubleChecked = get(key);
            if (doubleChecked != null) {
                return (T) doubleChecked.get();
            }
            try {
                T loaded = valueLoader.call();
                put(key, loaded);
                return loaded;
            } catch (Exception ex) {
                throw new ValueRetrievalException(key, valueLoader, ex);
            }
        }
    }

    @Override
    public void put(Object key, @Nullable Object value) {
        store.put(key, new CacheEntry(value, clock.millis() + ttlMillis));
    }

    @Override
    public void evict(Object key) {
        store.remove(key);
    }

    @Override
    public void clear() {
        store.clear();
    }

    private boolean isExpired(CacheEntry entry) {
        return clock.millis() >= entry.expiresAtMillis();
    }

    private record CacheEntry(@Nullable Object value, long expiresAtMillis) {
    }
}
