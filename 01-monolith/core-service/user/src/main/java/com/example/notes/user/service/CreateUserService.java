package com.example.notes.user.service;

import com.example.notes.user.model.value.Password;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.value.Username;

public interface CreateUserService {

    User create(Username username, Password password);
}
