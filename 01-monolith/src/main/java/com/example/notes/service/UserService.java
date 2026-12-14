package com.example.notes.service;

import com.example.notes.model.Password;
import com.example.notes.model.User;
import com.example.notes.model.Username;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    User create(@Username String username, @Password String password);

    Optional<User> findByUUID(UUID uuid);
}
