package com.example.notes.storage.jpa;

import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserConstants;
import com.example.notes.user.model.UserCreatedAt;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.UserUpdatedAt;
import com.example.notes.user.model.UserVersion;
import com.example.notes.user.model.Username;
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

    @Column(name = JPAConstants.USERNAME, nullable = false, length = UserConstants.USERNAME_MAX_LENGTH)
    private String username;

    @Column(name = JPAConstants.NORMALIZED_USERNAME, unique = true, nullable = false, length = UserConstants.USERNAME_MAX_LENGTH)
    private String normalizedUsername;

    @Column(name = JPAConstants.PASSWORD_HASH, nullable = false, length = UserConstants.PASSWORD_HASH_MAX_LENGTH)
    private String passwordHash;

    protected JPAUser() {

    }

    static JPAUser from(User user, PasswordHash passwordHash) {
        JPAUser newUser = new JPAUser();
        newUser.uuid = user.getId().value();
        newUser.createdAt = user.getCreatedAt().value();
        newUser.updatedAt = user.getUpdatedAt().value();
        newUser.username = user.getUsername().value();
        newUser.normalizedUsername = user.getNormalizedUsername().value();
        newUser.passwordHash = passwordHash.value();
        return newUser;
    }

    User toUser() {
        long versionNumber = Objects.requireNonNull(this.version);
        UserVersion storedVersion = new UserVersion(versionNumber);
        UserCreatedAt storedCreatedAt = new UserCreatedAt(this.createdAt);
        UserUpdatedAt storedUpdatedAt = new UserUpdatedAt(this.updatedAt);
        Username storedUsername = new Username(this.username);
        UserId storedId = new UserId(this.uuid);
        return new User(storedId, storedVersion, storedCreatedAt, storedUpdatedAt, storedUsername);
    }

    PasswordHash toPasswordHash() {
        return new PasswordHash(this.passwordHash);
    }
}
