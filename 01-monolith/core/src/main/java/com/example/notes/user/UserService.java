package com.example.notes.user;

import java.util.Optional;

public interface UserService {

    User create(Username username, Password password);

    Optional<User> findById(UserId id);
}
