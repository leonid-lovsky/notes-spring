package com.example.notes.user.storage;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface ReadUserStorage {

    Optional<User> readById(UserId id);

    Optional<User> readByNormalizedUsername(String normalizedUsername);

    boolean existsByNormalizedUsername(String normalizedUsername);
}
