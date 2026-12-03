package com.crud.crud.config;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.crud.crud.model.Todo;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.TypeFactory;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    RedisCacheManager cacheManager(
            RedisConnectionFactory factory) {

        var objectMapper = JsonMapper.builder().build();
        RedisCacheConfiguration defaults =
            RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .computePrefixWith(cacheName -> "v2:" + cacheName + "::");

        RedisSerializer<Todo> todoSerializer =
                new JacksonJsonRedisSerializer<>(objectMapper, Todo.class);
        RedisSerializer<List<Todo>> todoListSerializer =
                new JacksonJsonRedisSerializer<>(
                        objectMapper,
                        TypeFactory.createDefaultInstance()
                                .constructCollectionType(List.class, Todo.class)
                );

        Map<String, RedisCacheConfiguration> cacheConfigurations = Map.of(
                "todos",
                defaults.serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(todoSerializer)
                ),
                "todoLists",
                defaults.serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(todoListSerializer)
                )
        );

        return RedisCacheManager.builder(factory)
            .cacheDefaults(defaults)
            .withInitialCacheConfigurations(cacheConfigurations)
            .disableCreateOnMissingCache()
            .build();
    }
}
 