package com.example.notes.user.storage.jpa;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserUpdatedAt;
import com.example.notes.user.domain.UserVersion;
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
@Table(name = "user")
class JPAUser {

    private static final int PASSWORD_HASH_MAX_CHARACTERS = 500;
    private static final int MILLISECOND_PRECISION = 3;

    @Id
    @Column(name = "uuid", nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false, secondPrecision = MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, secondPrecision = MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = "username", nullable = false, length = Username.MAX_CHARACTERS)
    private String username;

    @Column(name = "normalized_username", unique = true, nullable = false, length = Username.MAX_CHARACTERS)
    private String normalizedUsername;

    @Column(name = "password_hash", nullable = false, length = PASSWORD_HASH_MAX_CHARACTERS)
    private String passwordHash;

    protected JPAUser() {

    }

    static JPAUser forInsert(User user, PasswordHash passwordHash) {
        JPAUser newUser = new JPAUser();
        newUser.uuid = user.id().value();
        newUser.createdAt = user.createdAt().value();
        newUser.updatedAt = user.updatedAt().value();
        newUser.username = user.username().value();
        newUser.normalizedUsername = user.normalizedUsername().value();
        newUser.passwordHash = passwordHash.value();
        return newUser;
    }

    static JPAUser forUpdate(User user, PasswordHash passwordHash) {
        JPAUser updatedUser = forInsert(user, passwordHash);
        updatedUser.version = user.version().value();
        return updatedUser;
    }

    User toUser() {
        Long versionNumber = Objects.requireNonNull(this.version);
        UserVersion storedVersion = new UserVersion(versionNumber);
        UserCreatedAt storedCreatedAt = new UserCreatedAt(this.createdAt);
        UserUpdatedAt storedUpdatedAt = new UserUpdatedAt(this.updatedAt);
        Username storedUsername = new Username(this.username);
        UserId storedId = new UserId(this.uuid);
        return new User(storedId, storedUsername, storedVersion, storedCreatedAt, storedUpdatedAt);
    }

    PasswordHash toPasswordHash() {
        return new PasswordHash(this.passwordHash);
    }
}
