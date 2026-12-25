package com.example.notes.user.storage;

import com.example.notes.user.model.value.PasswordHash;
import com.example.notes.user.model.value.UserId;

import java.util.Optional;

public interface ReadPasswordHashStorage {

    Optional<PasswordHash> readByUserId(UserId userId);
}
