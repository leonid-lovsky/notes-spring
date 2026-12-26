package com.example.notes.storage.jpa.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.storage.jpa.JPAConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@jakarta.persistence.Entity
@Table(name = JPAConstants.USER)
class JPAUser {

    @Id
    @Column(name = JPAConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = JPAConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JPAConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JPAConstants.MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = JPAConstants.UPDATED_AT, nullable = false, secondPrecision = JPAConstants.MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = JPAConstants.USERNAME, nullable = false, length = UserConstants.USERNAME_MAX_CHARACTERS)
    private String username;

    @Column(name = JPAConstants.NORMALIZED_USERNAME, unique = true, nullable = false, length = UserConstants.USERNAME_MAX_CHARACTERS)
    private String normalizedUsername;

    @Column(name = JPAConstants.PASSWORD_HASH, nullable = false, length = JPAConstants.PASSWORD_HASH_MAX_CHARACTERS)
    private String passwordHash;

    protected JPAUser() {

    }

    static JPAUser from(Entity<User, UserId> user, PasswordHash passwordHash) {
        JPAUser newUser = new JPAUser();
        newUser.uuid = user.id().value();
        newUser.createdAt = user.createdAt().value();
        newUser.updatedAt = user.updatedAt().value();
        newUser.username = user.attributes().username().value();
        newUser.normalizedUsername = user.attributes().normalizedUsername().value();
        newUser.passwordHash = passwordHash.value();
        return newUser;
    }

    Entity<User, UserId> toUser() {
        Long versionNumber = Objects.requireNonNull(this.version);
        EntityVersion storedVersion = new EntityVersion(versionNumber);
        EntityCreatedAt storedCreatedAt = new EntityCreatedAt(this.createdAt);
        EntityUpdatedAt storedUpdatedAt = new EntityUpdatedAt(this.updatedAt);
        Username storedUsername = new Username(this.username);
        UserId storedId = new UserId(this.uuid);
        User storedAttributes = new User(storedUsername);
        return new Entity<>(storedId, storedAttributes, storedVersion, storedCreatedAt, storedUpdatedAt);
    }

    PasswordHash toPasswordHash() {
        return new PasswordHash(this.passwordHash);
    }
}
