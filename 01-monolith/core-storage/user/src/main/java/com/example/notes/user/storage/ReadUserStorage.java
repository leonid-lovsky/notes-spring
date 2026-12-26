package com.example.notes.user.storage;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;

import java.util.Optional;

public interface ReadUserStorage {

    Optional<Entity<User, UserId>> readById(UserId id);

    Optional<Entity<User, UserId>> readByNormalizedUsername(NormalizedUsername normalizedUsername);

    boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername);
}
