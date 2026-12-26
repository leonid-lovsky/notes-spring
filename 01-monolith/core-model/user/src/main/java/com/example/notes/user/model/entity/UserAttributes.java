package com.example.notes.user.model.entity;

import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.user.model.values.Username;
import com.example.notes.validation.Validatable;

import java.util.Objects;

record UserAttributes(Username username) implements Validatable {

    @Override
    public void validate() {
        Objects.requireNonNull(this.username, UserConstants.USERNAME_NULL_MESSAGE);
    }
}
