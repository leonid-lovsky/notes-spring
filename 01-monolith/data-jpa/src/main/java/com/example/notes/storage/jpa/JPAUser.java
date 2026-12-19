package com.example.notes.storage.jpa;

import com.example.notes.model.ModelConstants;
import com.example.notes.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = JPAConstants.USER)
class JPAUser {

    @Id
    @Column(name = JPAConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    // null until the insert, which tells Spring Data that the record is new
    @Nullable
    @Version
    @Column(name = JPAConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JPAConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JPAConstants.DATE_PRECISION)
    private Instant createdAt;

    @Column(name = JPAConstants.UPDATED_AT, nullable = false, secondPrecision = JPAConstants.DATE_PRECISION)
    private Instant updatedAt;

    @Column(name = JPAConstants.USERNAME, nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String username;

    @Column(name = JPAConstants.NORMALIZED_USERNAME, unique = true, nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String normalizedUsername;

    @Column(name = JPAConstants.PASSWORD_HASH, nullable = false, length = ModelConstants.PASSWORD_HASH_MAX_LENGTH)
    private String passwordHash;

    protected JPAUser() {

    }

    static JPAUser from(User user) {
        JPAUser newUser = new JPAUser();
        newUser.uuid = user.getUUID();
        newUser.createdAt = user.getCreatedAt();
        newUser.updatedAt = user.getUpdatedAt();
        newUser.username = user.getUsername();
        newUser.normalizedUsername = user.getNormalizedUsername();
        newUser.passwordHash = user.getPasswordHash();
        return newUser;
    }

    User toUser() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new User(this.uuid, storedVersion, this.createdAt, this.updatedAt, this.username, this.passwordHash);
    }

    // Hibernate reads the key of a reference without loading the user only through a public getter named after the field
    public UUID getUuid() {
        return this.uuid;
    }
}
