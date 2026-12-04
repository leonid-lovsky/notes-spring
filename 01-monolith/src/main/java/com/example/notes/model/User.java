package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "user")
public class User extends BaseEntity {

    @Username
    @Column(name = "username", nullable = false, unique = true, length = Username.MAX_LENGTH)
    private String username;

    @Column(name = "normalized_username", nullable = false, unique = true, length = Username.MAX_LENGTH)
    private String normalizedUsername;

    protected User() {

    }

    public User(String username) {
        Objects.requireNonNull(username, "username must not be null");
        this.username = username;
        this.normalizedUsername = normalize(username);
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
}
