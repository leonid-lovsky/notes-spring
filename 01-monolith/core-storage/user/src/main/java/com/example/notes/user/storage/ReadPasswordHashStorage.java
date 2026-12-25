package com.example.notes.user.storage;

import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.values.UserId;

import java.util.Optional;

public interface ReadPasswordHashStorage {

    Optional<PasswordHash> readByUserId(UserId userId);
}
