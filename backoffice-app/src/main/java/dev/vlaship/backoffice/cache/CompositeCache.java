package dev.vlaship.backoffice.cache;

import com.github.benmanes.caffeine.cache.Cache;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.support.AbstractValueAdaptingCache;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.concurrent.Callable;

public class CompositeCache extends AbstractValueAdaptingCache {

    private final String name;
    private final Cache<Object, Object> caffeineCache;
    private final RedisTemplate<String, Object> redisTemplate;
    private final Duration l2Ttl;

    public CompositeCache(
            String name,
            Cache<Object, Object> caffeineCache,
            RedisTemplate<String, Object> redisTemplate,
            Duration l2Ttl
    ) {
        super(true);
        this.name = name;
        this.caffeineCache = caffeineCache;
        this.redisTemplate = redisTemplate;
        this.l2Ttl = l2Ttl;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getNativeCache() {
        return this;
    }

    @Override
    @Nullable
    protected Object lookup(Object key) {
        var l1 = caffeineCache.getIfPresent(key);
        if (l1 != null) {
            return l1;
        }
        var l2 = redisTemplate.opsForValue().get(redisKey(key));
        if (l2 != null) {
            caffeineCache.put(key, l2);
        }
        return l2;
    }

    @Override
    public void put(Object key, Object value) {
        var stored = toStoreValue(value);
        caffeineCache.put(key, stored);
        redisTemplate.opsForValue().set(redisKey(key), stored, l2Ttl);
    }

    @Override
    public void evict(Object key) {
        caffeineCache.invalidate(key);
        redisTemplate.delete(redisKey(key));
    }

    @Override
    public void clear() {
        caffeineCache.invalidateAll();
        var keys = redisTemplate.keys(name + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(Object key, Callable<T> valueLoader) {
        var stored = lookup(key);
        if (stored != null) {
            return (T) fromStoreValue(stored);
        }
        try {
            var loaded = valueLoader.call();
            put(key, loaded);
            return loaded;
        } catch (Exception e) {
            throw new ValueRetrievalException(key, valueLoader, e);
        }
    }

    private String redisKey(Object key) {
        return name + ":" + key;
    }
}
