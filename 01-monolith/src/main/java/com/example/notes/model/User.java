package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user")
public class User {

    public static final int USERNAME_MAX_LENGTH = 32;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid;

    @Username
    @Column(name = "username", nullable = false, unique = true, length = USERNAME_MAX_LENGTH)
    private String username;

    @Column(name = "normalized_username", nullable = false, unique = true, length = USERNAME_MAX_LENGTH)
    private String normalizedUsername;

    protected User() {

    }

    public User(String username) {
        Objects.requireNonNull(username, "username must not be null");
        this.uuid = UUID.randomUUID();
        this.username = username;
        this.normalizedUsername = normalize(username);
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public String getUsername() {
        return this.username;
    }

    public String getNormalizedUsername() {
        return this.normalizedUsername;
    }
}
