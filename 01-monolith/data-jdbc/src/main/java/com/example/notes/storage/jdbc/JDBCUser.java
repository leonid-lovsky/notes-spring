package com.example.notes.storage.jdbc;

import com.example.notes.model.User;
import com.example.notes.storage.StorageConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Table(StorageConstants.USER)
record JDBCUser(
    @Id @Column(StorageConstants.UUID) UUID uuid,
    @Nullable @Version @Column(StorageConstants.VERSION) Long version,
    @Column(StorageConstants.USERNAME) String username,
    @Column(StorageConstants.NORMALIZED_USERNAME) String normalizedUsername,
    @Column(StorageConstants.PASSWORD_HASH) String passwordHash
) {

    static JDBCUser from(User user) {
        return new JDBCUser(user.getUUID(), null, user.getUsername(), user.getNormalizedUsername(), user.getPasswordHash());
    }

    User toUser() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new User(this.uuid, storedVersion, this.username, this.passwordHash);
    }
}
