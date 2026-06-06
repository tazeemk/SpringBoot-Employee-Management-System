package com.dtc.cwms.config;

import com.dtc.cwms.dto.ActiveWorkerDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
public class RedisConfig implements CachingConfigurer {

    private static final Logger log = LogManager.getLogger(RedisConfig.class);

    @Value("${cwms.redis.enabled:true}")
    private boolean redisEnabled;

    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @Bean
    public RedisTemplate<String, ActiveWorkerDTO> activeWorkerRedisTemplate(
            RedisConnectionFactory factory) {
        RedisTemplate<String, ActiveWorkerDTO> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer(redisObjectMapper()));
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer(redisObjectMapper()));
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(16))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer(redisObjectMapper())))
                .disableCachingNullValues();

        return RedisCacheManager.builder(factory)
                .cacheDefaults(config)
                .build();
    }

    // LF-202: Graceful degradation on Redis errors
    @Override
    public CacheErrorHandler errorHandler() {
        return new GracefulCacheErrorHandler();
    }

    static class GracefulCacheErrorHandler implements CacheErrorHandler {

        private static final Logger log = LogManager.getLogger(GracefulCacheErrorHandler.class);

        @Override
        public void handleCacheGetError(RuntimeException e, org.springframework.cache.Cache cache, Object key) {
            log.warn("[Redis] Cache GET failed for cache='{}' key='{}': {} — falling back to DB",
                    cache.getName(), key, e.getMessage());
        }

        @Override
        public void handleCachePutError(RuntimeException e, org.springframework.cache.Cache cache,
                                        Object key, Object value) {
            log.warn("[Redis] Cache PUT failed for cache='{}' key='{}': {}",
                    cache.getName(), key, e.getMessage());
        }

        @Override
        public void handleCacheEvictError(RuntimeException e, org.springframework.cache.Cache cache, Object key) {
            log.warn("[Redis] Cache EVICT failed for cache='{}' key='{}': {}",
                    cache.getName(), key, e.getMessage());
        }

        @Override
        public void handleCacheClearError(RuntimeException e, org.springframework.cache.Cache cache) {
            log.warn("[Redis] Cache CLEAR failed for cache='{}': {}", cache.getName(), e.getMessage());
        }
    }
}
