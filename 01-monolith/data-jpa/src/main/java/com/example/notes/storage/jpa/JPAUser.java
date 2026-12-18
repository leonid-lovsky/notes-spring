package com.example.notes.storage.jpa;

import com.example.notes.model.ModelConstants;
import com.example.notes.model.User;
import com.example.notes.storage.StorageConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = StorageConstants.USER)
class JPAUser {

    @Id
    @Column(name = StorageConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    // null until the insert, which tells Spring Data that the record is new
    @Nullable
    @Version
    @Column(name = StorageConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = StorageConstants.USERNAME, nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String username;

    @Column(name = StorageConstants.NORMALIZED_USERNAME, unique = true, nullable = false, length = ModelConstants.USERNAME_MAX_LENGTH)
    private String normalizedUsername;

    @Column(name = StorageConstants.PASSWORD_HASH, nullable = false, length = ModelConstants.PASSWORD_HASH_MAX_LENGTH)
    private String passwordHash;

    protected JPAUser() {

    }

    static JPAUser from(User user) {
        JPAUser newUser = new JPAUser();
        newUser.uuid = user.getUUID();
        newUser.username = user.getUsername();
        newUser.normalizedUsername = user.getNormalizedUsername();
        newUser.passwordHash = user.getPasswordHash();
        return newUser;
    }

    User toUser() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new User(this.uuid, storedVersion, this.username, this.passwordHash);
    }

    // Hibernate reads the key of a reference without loading the user only through a public getter named after the field
    public UUID getUuid() {
        return this.uuid;
    }
}
