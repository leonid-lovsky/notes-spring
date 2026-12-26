package com.example.notes.user.service;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;

import java.util.Optional;

public interface ReadUserService {

    Optional<Entity<User, UserId>> readById(UserId id);
}
