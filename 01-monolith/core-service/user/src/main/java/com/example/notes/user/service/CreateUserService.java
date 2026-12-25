package com.example.notes.user.service;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.Username;

public interface CreateUserService {

    User create(Username username, Password password);
}
