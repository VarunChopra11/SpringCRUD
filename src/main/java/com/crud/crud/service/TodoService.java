
package com.crud.crud.service;

import com.crud.crud.model.Todo;
import com.crud.crud.dto.CreateTodoRequest;
import com.crud.crud.dto.UpdateTodoRequest;
import com.crud.crud.repository.TodoRepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final MongoTemplate mongoTemplate;

    public TodoService(
            TodoRepository todoRepository,
            MongoTemplate mongoTemplate
    ) {
        this.todoRepository = todoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Todo createTodo(CreateTodoRequest req, String userId) {
        LocalDateTime now = LocalDateTime.now();

        Todo todo = new Todo(
                null,
                req.title(),
                req.description(),
                false,
                req.priority() == null ? "medium" : req.priority().toLowerCase(Locale.ROOT),
                req.category() == null ? "General" : req.category(),
                req.dueDate(),
                userId,
                now,
                now
        );

        return todoRepository.save(todo);
    }

    public List<Todo> getAllTodos(
            String userId,
            String status,
            String priority,
            String search
    ) {
        List<Criteria> filters = new ArrayList<>();

        filters.add(Criteria.where("userId").is(userId));

        if (status != null && !status.equalsIgnoreCase("all")) {
            if (status.equalsIgnoreCase("completed")) {
                filters.add(Criteria.where("completed").is(true));
            } else if (status.equalsIgnoreCase("pending")) {
                filters.add(Criteria.where("completed").is(false));
            } else {
                throw new IllegalArgumentException("Invalid status filter");
            }
        }

        if (priority != null && !priority.isBlank()) {
            filters.add(Criteria.where("priority")
                    .is(priority.toLowerCase(Locale.ROOT)));
        }

        if (search != null && !search.isBlank()) {
            String pattern = ".*" + Pattern.quote(search.trim()) + ".*";

            filters.add(new Criteria().orOperator(
                    Criteria.where("title").regex(pattern, "i"),
                    Criteria.where("description").regex(pattern, "i"),
                    Criteria.where("category").regex(pattern, "i")
            ));
        }

        Query query = new Query(
                new Criteria().andOperator(filters.toArray(new Criteria[0]))
        );

        return mongoTemplate.find(query, Todo.class);
    }

    public Optional<Todo> getTodoById(String id, String userId) {
        Query query = Query.query(
                Criteria.where("_id").is(id)
                        .and("userId").is(userId)
        );

        return Optional.ofNullable(
                mongoTemplate.findOne(query, Todo.class)
        );
    }

    public Optional<Todo> updateTodo(
            String id,
            UpdateTodoRequest req,
            String userId
    ) {
        return getTodoById(id, userId).map(existing -> {

            Todo updated = new Todo(
                    existing.id(),
                    req.title() != null ? req.title() : existing.title(),
                    req.description() != null ? req.description() : existing.description(),
                    req.completed() != null ? req.completed() : existing.completed(),
                    req.priority() != null
                            ? req.priority().toLowerCase(Locale.ROOT)
                            : existing.priority(),
                    req.category() != null ? req.category() : existing.category(),
                    req.dueDate() != null ? req.dueDate() : existing.dueDate(),
                    existing.userId(),
                    existing.createdAt(),
                    LocalDateTime.now()
            );

            return todoRepository.save(updated);
        });
    }

    public Optional<Todo> toggleTodo(
            String id,
            Boolean completed,
            String userId
    ) {
        return getTodoById(id, userId).map(existing -> {

            Todo updated = new Todo(
                    existing.id(),
                    existing.title(),
                    existing.description(),
                    completed,
                    existing.priority(),
                    existing.category(),
                    existing.dueDate(),
                    existing.userId(),
                    existing.createdAt(),
                    LocalDateTime.now()
            );

            return todoRepository.save(updated);
        });
    }

    public boolean deleteTodo(String id, String userId) {
        Query query = Query.query(
                Criteria.where("_id").is(id)
                        .and("userId").is(userId)
        );

        return mongoTemplate.remove(query, Todo.class)
                .getDeletedCount() > 0;
    }

    public long deleteCompletedTodos(String userId) {
        Query query = Query.query(
                Criteria.where("userId").is(userId)
                        .and("completed").is(true)
        );

        return mongoTemplate.remove(query, Todo.class)
                .getDeletedCount();
    }
}
