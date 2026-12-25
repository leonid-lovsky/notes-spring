package com.example.notes.user.storage;

import com.example.notes.user.model.value.NormalizedUsername;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.value.UserId;

import java.util.Optional;

public interface ReadUserStorage {

    Optional<User> readById(UserId id);

    Optional<User> readByNormalizedUsername(NormalizedUsername normalizedUsername);

    boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername);
}
