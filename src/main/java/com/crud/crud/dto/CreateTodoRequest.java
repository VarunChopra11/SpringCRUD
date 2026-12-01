package com.crud.crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateTodoRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title cannot exceed 255 characters") String title,
        @Size(max = 1000, message = "Description cannot exceed 1000 characters") String description,
        @Pattern(regexp = "(?i)low|medium|high", message = "Priority must be low, medium, or high") String priority,
        @Size(max = 100, message = "Category cannot exceed 100 characters") String category,
        LocalDate dueDate
) {}
