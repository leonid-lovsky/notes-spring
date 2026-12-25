package com.example.notes.user.usecase;

import com.example.notes.user.model.UserConstants;
import com.example.notes.user.model.Username;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(Username username) {
        super(UserConstants.USERNAME_TAKEN_MESSAGE.formatted(username.value()));
    }
}
