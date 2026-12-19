package com.example.notes.user;

import com.example.notes.record.RecordConstants;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID uuid;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;

    @Username
    private final String username;

    private final String normalizedUsername;
    private final String passwordHash;

    public User(UUID uuid, Instant createdAt, String username, String passwordHash) {
        this(uuid, RecordConstants.INITIAL_VERSION, createdAt, createdAt, username, passwordHash);
    }

    public User(UUID uuid, long version, Instant createdAt, Instant updatedAt, String username, String passwordHash) {
        this.uuid = Objects.requireNonNull(uuid, RecordConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, RecordConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, RecordConstants.UPDATED_AT_NULL_MESSAGE);
        this.username = Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
        this.normalizedUsername = normalize(username);
        this.passwordHash = Objects.requireNonNull(passwordHash, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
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

    public String getUsername() {
        return this.username;
    }

    public String getNormalizedUsername() {
        return this.normalizedUsername;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }
}
