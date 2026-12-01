package com.crud.crud.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "todos")
public record Todo(

    @Id String id,
    @NotBlank(message = "Title is required") @Size(max = 255, message = "Title cannot exceed 255 characters") String title,
    @Size(max = 1000, message = "Description cannot exceed 1000 characters") String description,
    @NotNull Boolean completed,
    @NotBlank(message = "Priority is required") @Pattern(regexp = "(?i)low|medium|high", message = "Priority must be low, medium, or high") String priority,
    @Size(max = 100, message = "Category cannot exceed 100 characters") String category,
    LocalDate dueDate,
    @NotBlank(message = "User ID is required") String userId,
    @NotNull LocalDateTime createdAt,
    @NotNull LocalDateTime updatedAt
) {}