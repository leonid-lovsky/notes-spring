package com.example.notes.user.model;

import com.example.notes.validation.Validatable;

import java.util.Objects;

public record User(Username username) implements Validatable {

    @Override
    public void validate() {
        Objects.requireNonNull(this.username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public NormalizedUsername normalizedUsername() {
        return this.username.normalized();
    }
}
