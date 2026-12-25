package com.example.notes.user.port.in;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface FindUserUseCase {

    Optional<User> findById(UserId id);
}
