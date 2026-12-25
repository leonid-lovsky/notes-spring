package com.example.notes.user.model;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

@SuppressWarnings("ClassCanBeRecord")
public final class User {

    private final UserId id;
    private final UserVersion version;
    private final UserCreatedAt createdAt;
    private final UserUpdatedAt updatedAt;
    private final Username username;

    public User(UserId id, UserCreatedAt createdAt, Username username) {
        UserUpdatedAt initialUpdatedAt = new UserUpdatedAt(createdAt.value());
        this(id, UserVersion.INITIAL, createdAt, initialUpdatedAt, username);
    }

    public User(UserId id, UserVersion version, UserCreatedAt createdAt, UserUpdatedAt updatedAt, Username username) {
        this.id = Objects.requireNonNull(id, UserConstants.ID_NULL_MESSAGE);
        this.version = Objects.requireNonNull(version, UserConstants.VERSION_NULL_MESSAGE);
        this.createdAt = Objects.requireNonNull(createdAt, UserConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, UserConstants.UPDATED_AT_NULL_MESSAGE);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public UserId getId() {
        return this.id;
    }

    public UserVersion getVersion() {
        return this.version;
    }

    public UserCreatedAt getCreatedAt() {
        return this.createdAt;
    }

    public UserUpdatedAt getUpdatedAt() {
        return this.updatedAt;
    }

    public Username getUsername() {
        return this.username;
    }

    public NormalizedUsername getNormalizedUsername() {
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
