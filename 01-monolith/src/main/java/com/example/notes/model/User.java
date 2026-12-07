package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "user")
public class User extends BaseEntity {

    private static final int PASSWORD_HASH_MAX_LENGTH = 500;

    @Username
    @Column(name = "username", nullable = false, unique = true, length = Username.MAX_LENGTH)
    private String username;

    @NormalizedUsername
    @Column(name = "normalized_username", nullable = false, unique = true, length = Username.MAX_LENGTH)
    private String normalizedUsername;

    @Column(name = "password_hash", nullable = false, length = PASSWORD_HASH_MAX_LENGTH)
    private String passwordHash;

    protected User() {

    }

    public User(String username, String passwordHash) {
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        this.username = username;
        this.normalizedUsername = normalize(username);
        this.passwordHash = passwordHash;
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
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
