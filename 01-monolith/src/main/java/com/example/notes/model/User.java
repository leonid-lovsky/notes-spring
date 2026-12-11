package com.example.notes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "user")
public class User extends BaseEntity {

    @Username
    @Column(name = "username", nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String username;

    @Column(name = "normalized_username", unique = true, nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String normalizedUsername;

    @Column(name = "password_hash", nullable = false, length = ModelConstants.PASSWORD_HASH_MAX_LENGTH)
    private String passwordHash;

    protected User() {

    }

    public User(String username, String passwordHash) {
        this.username = Objects.requireNonNull(username, ModelConstants.USERNAME_NULL_MESSAGE);
        this.normalizedUsername = normalize(username);
        this.passwordHash = Objects.requireNonNull(passwordHash, ModelConstants.PASSWORD_HASH_NULL_MESSAGE);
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
