package com.example.notes.user.storage;

import com.example.notes.common.model.Entity;
import com.example.notes.user.model.NormalizedUsername;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface ReadUserStorage {

    Optional<Entity<User, UserId>> readById(UserId id);

    Optional<Entity<User, UserId>> readByNormalizedUsername(NormalizedUsername normalizedUsername);

    boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername);
}
