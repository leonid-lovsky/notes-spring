package com.example.notes.user.storage;

import com.example.notes.user.model.UserId;
import com.example.notes.common.model.Entity;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;

public interface CreateUserStorage {

    UserCreation create(Entity<User, UserId> user, PasswordHash passwordHash);
}
