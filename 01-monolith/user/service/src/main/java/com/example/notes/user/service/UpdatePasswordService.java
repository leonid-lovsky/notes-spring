package com.example.notes.user.service;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;

import java.util.Optional;

public interface UpdatePasswordService {

    Optional<User> update(UserId id, Password currentPassword, Password newPassword);
}
