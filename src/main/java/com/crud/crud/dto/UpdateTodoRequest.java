package com.crud.crud.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTodoRequest(
        @Size(min = 1, max = 255, message = "Title must contain 1 to 255 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Title cannot be blank")
        String title,
        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,
        Boolean completed,
        @Pattern(regexp = "(?i)low|medium|high", message = "Priority must be low, medium, or high")
        String priority,
        @Size(max = 100, message = "Category cannot exceed 100 characters")
        String category,
        LocalDate dueDate
) {}
