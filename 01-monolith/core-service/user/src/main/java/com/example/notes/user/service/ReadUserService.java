package com.example.notes.user.service;

import com.example.notes.common.model.Entity;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;

import java.util.Optional;

public interface ReadUserService {

    Optional<Entity<User, UserId>> readById(UserId id);
}
