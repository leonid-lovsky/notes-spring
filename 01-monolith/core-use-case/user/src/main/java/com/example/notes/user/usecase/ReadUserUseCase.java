package com.example.notes.user.usecase;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface ReadUserUseCase {

    Optional<User> readById(UserId id);
}
