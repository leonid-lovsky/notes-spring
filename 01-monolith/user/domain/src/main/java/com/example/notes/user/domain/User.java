package com.example.notes.user.domain;

import com.example.notes.core.domain.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record User(UserId id, Username username, UserVersion version, UserCreatedAt createdAt, UserUpdatedAt updatedAt) implements AggregateRoot<User, UserId> {

    public User {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt %s must not be before createdAt %s".formatted(updatedAt.value(), createdAt.value()));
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
