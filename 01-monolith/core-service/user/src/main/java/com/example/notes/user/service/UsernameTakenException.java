package com.example.notes.user.service;

import com.example.notes.user.model.values.Username;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(Username username) {
        super(UserServiceConstants.USERNAME_TAKEN_MESSAGE.formatted(username.value()));
    }
}
