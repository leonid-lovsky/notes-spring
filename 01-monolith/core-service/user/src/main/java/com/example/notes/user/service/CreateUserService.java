package com.example.notes.user.service;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.User;
import com.example.notes.user.model.Username;

public interface CreateUserService {

    User create(Username username, Password password);
}
