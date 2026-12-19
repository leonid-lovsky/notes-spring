package com.example.notes.user;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    User create(@Username String username, @Password String password);

    Optional<User> findByUUID(UUID uuid);
}
