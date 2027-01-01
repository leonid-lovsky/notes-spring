package com.example.notes.user.storage.jpa;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserConstants;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.core.storage.jpa.JpaConstants;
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
@Table(name = JpaUserConstants.USER)
class JpaUser {

    @Id
    @Column(name = JpaConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = JpaConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JpaConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JpaConstants.MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = JpaConstants.UPDATED_AT, nullable = false, secondPrecision = JpaConstants.MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = JpaUserConstants.USERNAME, nullable = false, length = UserConstants.USERNAME_MAX_CHARACTERS)
    private String username;

    @Column(name = JpaUserConstants.NORMALIZED_USERNAME, unique = true, nullable = false, length = UserConstants.USERNAME_MAX_CHARACTERS)
    private String normalizedUsername;

    @Column(name = JpaUserConstants.PASSWORD_HASH, nullable = false, length = JpaUserConstants.PASSWORD_HASH_MAX_CHARACTERS)
    private String passwordHash;

    protected JpaUser() {

    }

    static JpaUser from(User user, PasswordHash passwordHash) {
        JpaUser newUser = new JpaUser();
        newUser.uuid = user.id().value();
        newUser.createdAt = user.createdAt().value();
        newUser.updatedAt = user.updatedAt().value();
        newUser.username = user.username().value();
        newUser.normalizedUsername = user.normalizedUsername().value();
        newUser.passwordHash = passwordHash.value();
        return newUser;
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
