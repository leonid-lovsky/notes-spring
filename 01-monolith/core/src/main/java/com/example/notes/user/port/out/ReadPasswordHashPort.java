package com.example.notes.user.port.out;

import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface ReadPasswordHashPort {

    Optional<PasswordHash> readByUserId(UserId userId);
}
