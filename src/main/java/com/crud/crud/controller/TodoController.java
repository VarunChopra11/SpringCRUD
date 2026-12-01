package com.crud.crud.controller;

import com.crud.crud.model.Todo;
import com.crud.crud.dto.CreateTodoRequest;
import com.crud.crud.dto.UpdateTodoRequest;
import com.crud.crud.service.TodoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<Todo> create(
            @Valid @RequestBody CreateTodoRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.createTodo(request, jwt.getSubject()));
    }

    @GetMapping
    public List<Todo> getAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search
    ) {
        return todoService.getAllTodos(
                jwt.getSubject(), status, priority, search
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Todo> getById(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return todoService.getTodoById(id, jwt.getSubject())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Todo> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateTodoRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return todoService.updateTodo(id, request, jwt.getSubject())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Todo> toggle(
            @PathVariable String id,
            @Valid @RequestBody ToggleRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return todoService.toggleTodo(
                id, request.completed(), jwt.getSubject()
        )
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return todoService.deleteTodo(id, jwt.getSubject())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/completed")
    public ResponseEntity<Map<String, Object>> deleteCompleted(
            @AuthenticationPrincipal Jwt jwt
    ) {
        long deletedCount = todoService.deleteCompletedTodos(jwt.getSubject());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "deletedCount", deletedCount
        ));
    }

    public record ToggleRequest(
            @NotNull Boolean completed
    ) {}
}
