package com.example.notes.user.model;

import com.example.notes.record.RecordConstants;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

@SuppressWarnings("ClassCanBeRecord")
public final class User {

    private final UserId id;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(UserId id, Instant createdAt, Username username, PasswordHash passwordHash) {
        this(id, RecordConstants.INITIAL_VERSION, createdAt, createdAt, username, passwordHash);
    }

    public User(UserId id, long version, Instant createdAt, Instant updatedAt, Username username, PasswordHash passwordHash) {
        this.id = Objects.requireNonNull(id, RecordConstants.ID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, RecordConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, RecordConstants.UPDATED_AT_NULL_MESSAGE);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
        this.passwordHash = Objects.requireNonNull(passwordHash, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    public UserId getId() {
        return this.id;
    }

    public long getVersion() {
        return this.version;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public Username getUsername() {
        return this.username;
    }

    public String getNormalizedUsername() {
        return this.username.normalized();
    }

    public PasswordHash getPasswordHash() {
        return this.passwordHash;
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
