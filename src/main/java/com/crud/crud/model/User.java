package com.crud.crud.model;

import jakarta.validation.constraints.Email;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "users")
public record User(
    @Id String userId,
    @Email(message = "Email should be valid") String email,
    String firstName,
    String lastName,
    String imageUrl,
    boolean emailVerified,
    Instant createdAt,
    Instant updatedAt
) {}
