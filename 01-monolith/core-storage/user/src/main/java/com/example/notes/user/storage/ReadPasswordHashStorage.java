package com.example.notes.user.storage;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.UserId;

import java.util.Optional;

public interface ReadPasswordHashStorage {

    Optional<PasswordHash> readByUserId(UserId userId);
}
