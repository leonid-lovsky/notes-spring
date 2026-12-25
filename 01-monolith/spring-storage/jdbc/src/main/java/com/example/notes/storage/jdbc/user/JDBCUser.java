package com.example.notes.storage.jdbc.user;

import com.example.notes.user.model.value.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.value.UserCreatedAt;
import com.example.notes.user.model.value.UserId;
import com.example.notes.user.model.value.UserUpdatedAt;
import com.example.notes.user.model.value.UserVersion;
import com.example.notes.user.model.value.Username;
import com.example.notes.storage.jdbc.JDBCConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Table(JDBCConstants.USER)
record JDBCUser(
    @Id @Column(JDBCConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JDBCConstants.VERSION) Long version,
    @InsertOnlyProperty @Column(JDBCConstants.CREATED_AT) Instant createdAt,
    @Column(JDBCConstants.UPDATED_AT) Instant updatedAt,
    @Column(JDBCConstants.USERNAME) String username,
    @Column(JDBCConstants.NORMALIZED_USERNAME) String normalizedUsername,
    @Column(JDBCConstants.PASSWORD_HASH) String passwordHash
) {

    static JDBCUser from(User user, PasswordHash passwordHash) {
        return new JDBCUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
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
