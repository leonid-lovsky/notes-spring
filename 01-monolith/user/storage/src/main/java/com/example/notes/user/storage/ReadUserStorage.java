package com.example.notes.user.storage;

import com.example.notes.user.domain.NormalizedUsername;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;

import java.util.Optional;

public interface ReadUserStorage {

    Optional<User> readById(UserId id);

    Optional<User> readByNormalizedUsername(NormalizedUsername normalizedUsername);

    boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername);
}
