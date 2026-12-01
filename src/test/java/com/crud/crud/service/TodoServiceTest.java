package com.crud.crud.service;

import com.crud.crud.dto.CreateTodoRequest;
import com.crud.crud.model.Todo;
import com.crud.crud.repository.TodoRepository;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TodoServiceTest {

    @Test
    void createRequestAllowsOmittedOptionalAndServerManagedFields() {
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = validatorFactory.getValidator();
            CreateTodoRequest request = new CreateTodoRequest(
                    "A valid title", null, null, null, null);

            assertTrue(validator.validate(request).isEmpty());
        }
    }

    @Test
    void createRequestRejectsTitlesLongerThanApiLimit() {
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = validatorFactory.getValidator();
            CreateTodoRequest request = new CreateTodoRequest(
                    "x".repeat(256), null, null, null, null);

            Set<?> violations = validator.validate(request);

            assertEquals(1, violations.size());
        }
    }

    @Test
    void createUsesDefaultsAndAuthenticatedOwner() {
        TodoRepository todoRepository = mock(TodoRepository.class);
        TodoService todoService = new TodoService(todoRepository, mock(MongoTemplate.class));
        when(todoRepository.save(any(Todo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CreateTodoRequest request = new CreateTodoRequest(
                "A valid title", null, null, null, null);

        Todo created = todoService.createTodo(request, "clerk_user_123");

        ArgumentCaptor<Todo> savedTodo = ArgumentCaptor.forClass(Todo.class);
        verify(todoRepository).save(savedTodo.capture());
        assertEquals("medium", created.priority());
        assertEquals("General", created.category());
        assertEquals(false, created.completed());
        assertEquals("clerk_user_123", savedTodo.getValue().userId());
    }

    @Test
    void todoAndTodoListsCanBeSerializedForRedisCache() {
        Todo todo = new Todo(
                "todo-1", "Title", null, false, "medium", "General", null,
                "user-1", LocalDateTime.now(), LocalDateTime.now()
        );
        JdkSerializationRedisSerializer serializer = new JdkSerializationRedisSerializer();

        assertEquals(todo, serializer.deserialize(serializer.serialize(todo)));
        assertEquals(
                List.of(todo),
                serializer.deserialize(serializer.serialize(List.of(todo)))
        );
    }
}
