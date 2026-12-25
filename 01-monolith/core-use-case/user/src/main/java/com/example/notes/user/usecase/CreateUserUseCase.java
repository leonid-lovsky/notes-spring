package com.example.notes.user.usecase;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.User;
import com.example.notes.user.model.Username;

public interface CreateUserUseCase {

    User create(Username username, Password password);
}
