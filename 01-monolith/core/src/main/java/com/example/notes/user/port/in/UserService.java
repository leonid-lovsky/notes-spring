package com.example.notes.user.port.in;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;

import java.util.Optional;

public interface UserService {

    User create(Username username, Password password);

    Optional<User> findById(UserId id);
}
