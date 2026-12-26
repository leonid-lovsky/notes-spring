package com.example.notes.user.service;

import com.example.notes.user.model.UserId;
import com.example.notes.common.model.Entity;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.User;
import com.example.notes.user.model.Username;

public interface CreateUserService {

    Entity<User, UserId> create(Username username, Password password);
}
