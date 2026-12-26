package com.example.notes.user.model.entity;

import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

import java.util.Objects;

public final class User extends Entity<UserId> {

    private final Username username;

    public User(UserId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, Username username) {
        super(id, version, createdAt, updatedAt);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public User(UserId id, EntityCreatedAt createdAt, Username username) {
        super(id, createdAt);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public Username username() {
        return this.username;
    }

    public NormalizedUsername normalizedUsername() {
        return this.username.normalized();
    }

    @Override
    public String toString() {
        return UserConstants.USER_AS_TEXT.formatted(this.id(), this.version(), this.createdAt(), this.updatedAt(), this.username);
    }
}
