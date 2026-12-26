package com.example.notes.user.model.entity;

import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.user.model.values.Username;

import java.util.Objects;

record UserAttributes(Username username) {

    UserAttributes {
        Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }
}
