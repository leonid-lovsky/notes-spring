package com.example.notes.model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID uuid;
    private final long version;

    @Username
    private final String username;

    private final String normalizedUsername;
    private final String passwordHash;

    public User(UUID uuid, String username, String passwordHash) {
        this(uuid, ModelConstants.INITIAL_VERSION, username, passwordHash);
    }

    public User(UUID uuid, long version, String username, String passwordHash) {
        this.uuid = Objects.requireNonNull(uuid, ModelConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.username = Objects.requireNonNull(username, ModelConstants.USERNAME_NULL_MESSAGE);
        this.normalizedUsername = normalize(username);
        this.passwordHash = Objects.requireNonNull(passwordHash, ModelConstants.PASSWORD_HASH_NULL_MESSAGE);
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
