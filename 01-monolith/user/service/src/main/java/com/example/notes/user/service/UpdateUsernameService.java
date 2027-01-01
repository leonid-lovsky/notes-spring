package com.example.notes.user.service;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;

import java.util.Optional;

public interface UpdateUsernameService {

    Optional<User> update(UserId id, Username username);
}
