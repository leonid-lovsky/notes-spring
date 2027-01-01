package com.example.notes.user.domain;

import com.example.notes.core.domain.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record User(UserId id, Username username, UserVersion version, UserCreatedAt createdAt, UserUpdatedAt updatedAt) implements AggregateRoot<User, UserId> {

    public User {
        Objects.requireNonNull(id, UserConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
        Objects.requireNonNull(version, UserConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, UserConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, UserConstants.UPDATED_AT_NULL_MESSAGE);
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(UserConstants.UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt.value(), createdAt.value()));
        }
    }

    public User(UserId id, Username username, UserCreatedAt createdAt) {
        UserUpdatedAt initialUpdatedAt = new UserUpdatedAt(createdAt);
        this(id, username, UserVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    @Override
    public UserId getId() {
        return this.id;
    }

    public NormalizedUsername normalizedUsername() {
        return this.username.normalized();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof User otherUser && this.id.equals(otherUser.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
