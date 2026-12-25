package com.example.notes.user.service;

import com.example.notes.user.model.constant.UserConstants;
import com.example.notes.user.model.value.Username;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(Username username) {
        super(UserConstants.USERNAME_TAKEN_MESSAGE.formatted(username.value()));
    }
}
