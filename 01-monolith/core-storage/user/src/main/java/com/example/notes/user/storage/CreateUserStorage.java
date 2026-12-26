package com.example.notes.user.storage;

import com.example.notes.user.model.values.UserId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;

public interface CreateUserStorage {

    UserCreation create(Entity<User, UserId> user, PasswordHash passwordHash);
}
