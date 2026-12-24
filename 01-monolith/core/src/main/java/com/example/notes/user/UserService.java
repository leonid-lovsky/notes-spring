package com.example.notes.user;

import org.springframework.validation.annotation.Validated;

import java.util.Optional;
import java.util.UUID;

@Validated
public interface UserService {

    User create(Username username, @Password String password);

    Optional<User> findByUUID(UUID uuid);
}
