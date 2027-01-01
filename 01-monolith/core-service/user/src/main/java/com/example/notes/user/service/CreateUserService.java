package com.example.notes.user.service;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.Username;

public interface CreateUserService {

    User create(Username username, Password password);
}
