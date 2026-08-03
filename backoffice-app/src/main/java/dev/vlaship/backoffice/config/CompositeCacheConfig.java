package dev.vlaship.backoffice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import dev.vlaship.backoffice.cache.CompositeCache;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableCaching
@EnableConfigurationProperties(CacheProperties.class)
public class CompositeCacheConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        var template = new RedisTemplate<String, Object>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(GenericJacksonJsonRedisSerializer.builder().build());
        return template;
    }

    @Bean
    public CacheManager cacheManager(CacheProperties props, RedisTemplate<String, Object> redisTemplate) {
        var caches = props.entries().entrySet().stream()
                .map(e -> {
                    var name = e.getKey();
                    var config = e.getValue();
                    var caffeineCache = Caffeine.newBuilder()
                            .expireAfterWrite(config.l1Ttl())
                            .recordStats()
                            .build();
                    return new CompositeCache(name, caffeineCache, redisTemplate, config.l2Ttl());
                })
                .toList();
        var manager = new SimpleCacheManager();
        manager.setCaches(caches);
        return manager;
    }
}
