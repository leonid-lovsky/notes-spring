package com.example.notes.user;

import com.example.notes.record.RecordConstants;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID uuid;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(UUID uuid, Instant createdAt, Username username, PasswordHash passwordHash) {
        this(uuid, RecordConstants.INITIAL_VERSION, createdAt, createdAt, username, passwordHash);
    }

    public User(UUID uuid, long version, Instant createdAt, Instant updatedAt, Username username, PasswordHash passwordHash) {
        this.uuid = Objects.requireNonNull(uuid, RecordConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, RecordConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, RecordConstants.UPDATED_AT_NULL_MESSAGE);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
        this.passwordHash = Objects.requireNonNull(passwordHash, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    public UUID getUUID() {
        return this.uuid;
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
}
