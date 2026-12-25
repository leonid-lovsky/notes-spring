package com.example.notes.user.service;

import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;

import java.util.Optional;

public interface ReadUserService {

    Optional<User> readById(UserId id);
}
