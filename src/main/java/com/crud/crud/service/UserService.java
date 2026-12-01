package com.crud.crud.service;

import com.crud.crud.model.User;
import com.crud.crud.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User req) {
        return userRepository.save(req);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    public User syncClerkUser(User clerkUser) {
        Optional<User> existing = userRepository.findById(clerkUser.userId());
        Instant now = Instant.now();
        Instant createdAt = existing.map(User::createdAt).orElse(clerkUser.createdAt());
        if (createdAt == null) {
            createdAt = now;
        }

        Instant updatedAt = clerkUser.updatedAt() != null ? clerkUser.updatedAt() : now;
        if (existing.isPresent()
                && existing.get().updatedAt() != null
                && updatedAt.isBefore(existing.get().updatedAt())) {
            return existing.get();
        }

        return userRepository.save(new User(
                clerkUser.userId(),
                clerkUser.email(),
                clerkUser.firstName(),
                clerkUser.lastName(),
                clerkUser.imageUrl(),
                clerkUser.emailVerified(),
                createdAt,
                updatedAt
        ));
    }

    public void deleteClerkUser(String clerkUserId) {
        userRepository.deleteById(clerkUserId);
    }

    public Optional<User> updateUser(String id, User req) {
        return userRepository.findById(id)
                .map(existing -> userRepository.save(
                        new User(
                                existing.userId(),
                                req.email(),
                                req.firstName(),
                                req.lastName(),
                                req.imageUrl(),
                                req.emailVerified(),
                                existing.createdAt(),
                                Instant.now()
                        )));
    }

    public boolean deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }
}