package com.example.notes.user.service;

import com.example.notes.user.model.values.UserId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.Username;

public interface CreateUserService {

    Entity<User, UserId> create(Username username, Password password);
}
