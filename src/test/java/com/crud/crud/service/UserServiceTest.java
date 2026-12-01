package com.crud.crud.service;

import com.crud.crud.model.User;
import com.crud.crud.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Test
    void syncClerkUserPreservesOriginalCreationTimestamp() {
        UserRepository repository = mock(UserRepository.class);
        UserService userService = new UserService(repository);
        Instant originalCreatedAt = Instant.parse("2024-01-01T00:00:00Z");
        Instant clerkUpdatedAt = Instant.parse("2024-02-01T00:00:00Z");
        User existing = new User(
                "user_123", "old@example.com", "Old", "Name", null, false,
                originalCreatedAt, originalCreatedAt);
        User incoming = new User(
                "user_123", "new@example.com", "New", "Name", null, true,
                Instant.parse("2024-01-15T00:00:00Z"), clerkUpdatedAt);

        when(repository.findById("user_123")).thenReturn(Optional.of(existing));
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.syncClerkUser(incoming);

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(repository).save(savedUser.capture());
        assertEquals("new@example.com", savedUser.getValue().email());
        assertEquals(originalCreatedAt, savedUser.getValue().createdAt());
        assertEquals(clerkUpdatedAt, savedUser.getValue().updatedAt());
    }

    @Test
    void deleteClerkUserDeletesByClerkId() {
        UserRepository repository = mock(UserRepository.class);
        UserService userService = new UserService(repository);

        userService.deleteClerkUser("user_123");

        verify(repository).deleteById("user_123");
    }

    @Test
    void syncClerkUserIgnoresOlderUpdateEvents() {
        UserRepository repository = mock(UserRepository.class);
        UserService userService = new UserService(repository);
        Instant latestUpdate = Instant.parse("2024-02-01T00:00:00Z");
        User existing = new User(
                "user_123", "new@example.com", "New", "Name", null, true,
                Instant.parse("2024-01-01T00:00:00Z"), latestUpdate);
        User staleEvent = new User(
                "user_123", "old@example.com", "Old", "Name", null, false,
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2024-01-15T00:00:00Z"));

        when(repository.findById("user_123")).thenReturn(Optional.of(existing));

        User result = userService.syncClerkUser(staleEvent);

        assertEquals(existing, result);
        verify(repository, never()).save(any(User.class));
    }
}
