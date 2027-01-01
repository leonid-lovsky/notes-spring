package com.example.notes.user.service;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;

import java.util.Optional;

public interface ReadUserService {

    Optional<User> readById(UserId id);
}
