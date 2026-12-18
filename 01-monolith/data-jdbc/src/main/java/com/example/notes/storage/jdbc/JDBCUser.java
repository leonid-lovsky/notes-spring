package com.example.notes.storage.jdbc;

import com.example.notes.model.User;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Table(JDBCConstants.USER)
record JDBCUser(
    @Id @Column(JDBCConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JDBCConstants.VERSION) Long version,
    @Column(JDBCConstants.USERNAME) String username,
    @Column(JDBCConstants.NORMALIZED_USERNAME) String normalizedUsername,
    @Column(JDBCConstants.PASSWORD_HASH) String passwordHash
) {

    static JDBCUser from(User user) {
        return new JDBCUser(user.getUUID(), null, user.getUsername(), user.getNormalizedUsername(), user.getPasswordHash());
    }

    User toUser() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new User(this.uuid, storedVersion, this.username, this.passwordHash);
    }
}
