package com.example.notes.user;

import java.util.Optional;

public interface UserStorage {

    UserCreation create(User user);

    Optional<User> findById(UserId id);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    boolean existsByNormalizedUsername(String normalizedUsername);
}
