package com.example.notes.storage;

import com.example.notes.model.User;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;
import java.util.UUID;

@Validated
public interface UserStorage {

    UserCreation create(@Valid User user);

    Optional<User> findByUUID(UUID uuid);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    boolean existsByNormalizedUsername(String normalizedUsername);
}
