package com.example.notes.user.port.in;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.User;
import com.example.notes.user.model.Username;

public interface CreateUserUseCase {

    User create(Username username, Password password);
}
