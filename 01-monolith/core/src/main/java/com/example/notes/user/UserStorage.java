package com.example.notes.user;

import java.util.Optional;
import java.util.UUID;

public interface UserStorage {

    UserCreation create(User user);

    Optional<User> findByUUID(UUID uuid);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    boolean existsByNormalizedUsername(String normalizedUsername);
}
