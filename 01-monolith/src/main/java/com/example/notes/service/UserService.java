package com.example.notes.service;

import com.example.notes.model.Password;
import com.example.notes.model.User;
import com.example.notes.model.Username;

public interface UserService {

    User create(@Username String username, @Password String password);
}
