package com.crud.crud.config;

import com.crud.crud.model.Todo;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RedisConfigTest {

    @Test
    void todoAndTodoListCachesUseTypedJsonSerialization() {
        RedisCacheManager cacheManager = new RedisConfig()
                .cacheManager(mock(RedisConnectionFactory.class));
        cacheManager.afterPropertiesSet();
        assertNotNull(cacheManager.getCache("todos"));
        assertNotNull(cacheManager.getCache("todoLists"));
        RedisCacheConfiguration todoConfig =
                cacheManager.getCacheConfigurations().get("todos");
        RedisCacheConfiguration todoListConfig =
                cacheManager.getCacheConfigurations().get("todoLists");
        assertEquals("v2:todos::", todoConfig.getKeyPrefixFor("todos"));
        assertEquals("v2:todoLists::", todoListConfig.getKeyPrefixFor("todoLists"));
        Todo todo = new Todo(
                "todo-1", "Title", "Description", false, "medium", "General",
                LocalDate.of(2026, 12, 2), "user-1",
                LocalDateTime.of(2026, 12, 2, 17, 0),
                LocalDateTime.of(2026, 12, 2, 17, 1)
        );

        var serializedTodo = todoConfig.getValueSerializationPair().write(todo);
        var serializedTodoList =
                todoListConfig.getValueSerializationPair().write(List.of(todo));

        assertTrue(StandardCharsets.UTF_8.decode(serializedTodo.duplicate())
                .toString().startsWith("{"));
        assertTrue(StandardCharsets.UTF_8.decode(serializedTodoList.duplicate())
                .toString().startsWith("["));
        assertEquals(todo, todoConfig.getValueSerializationPair().read(serializedTodo));
        assertEquals(
                List.of(todo),
                todoListConfig.getValueSerializationPair().read(serializedTodoList)
        );
    }
}
