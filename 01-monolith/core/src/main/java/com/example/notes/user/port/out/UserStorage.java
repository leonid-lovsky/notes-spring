package com.example.notes.user.port.out;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface UserStorage {

    UserCreation create(User user);

    Optional<User> findById(UserId id);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    boolean existsByNormalizedUsername(String normalizedUsername);
}
