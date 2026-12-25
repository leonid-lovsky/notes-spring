package com.example.notes.user.model;

import com.example.notes.user.model.value.NormalizedUsername;
import com.example.notes.user.model.value.UserConstants;
import com.example.notes.user.model.value.UserCreatedAt;
import com.example.notes.user.model.value.UserId;
import com.example.notes.user.model.value.UserUpdatedAt;
import com.example.notes.user.model.value.UserVersion;
import com.example.notes.user.model.value.Username;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record User(UserId id, UserVersion version, UserCreatedAt createdAt, UserUpdatedAt updatedAt, Username username) {

    public User {
        Objects.requireNonNull(id, UserConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(version, UserConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, UserConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, UserConstants.UPDATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public User(UserId id, UserCreatedAt createdAt, Username username) {
        UserUpdatedAt initialUpdatedAt = new UserUpdatedAt(createdAt.value());
        this(id, UserVersion.INITIAL, createdAt, initialUpdatedAt, username);
    }

    public NormalizedUsername normalizedUsername() {
        return this.username.normalized();
    }

    // an entity is the same one while its identifier is the same, whatever its other data
    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof User otherUser && this.id.equals(otherUser.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
