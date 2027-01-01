package com.example.notes.user.storage;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;

public interface CreateUserStorage {

    UserCreation create(User user, PasswordHash passwordHash);
}
