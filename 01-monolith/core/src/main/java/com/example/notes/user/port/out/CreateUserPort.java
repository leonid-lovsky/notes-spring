package com.example.notes.user.port.out;

import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;

public interface CreateUserPort {

    UserCreation create(User user, PasswordHash passwordHash);
}
