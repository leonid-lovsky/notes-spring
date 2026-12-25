package com.example.notes.user.storage;

import com.example.notes.user.model.value.PasswordHash;
import com.example.notes.user.model.entity.User;

public interface CreateUserStorage {

    UserCreation create(User user, PasswordHash passwordHash);
}
