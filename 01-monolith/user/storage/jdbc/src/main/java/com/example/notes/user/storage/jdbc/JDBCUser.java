package com.example.notes.user.storage.jdbc;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserUpdatedAt;
import com.example.notes.user.domain.UserVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Table("user")
record JDBCUser(
    @Id @Column("uuid") UUID uuid,
    @Nullable @Version @Column("version") Long version,
    @InsertOnlyProperty @Column("created_at") Instant createdAt,
    @Column("updated_at") Instant updatedAt,
    @Column("username") String username,
    @Column("normalized_username") String normalizedUsername,
    @Column("password_hash") String passwordHash
) {

    static JDBCUser forInsert(User user, PasswordHash passwordHash) {
        return new JDBCUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
    }

    static JDBCUser forUpdate(User user, PasswordHash passwordHash) {
        Long replacedVersion = user.version().value();
        return new JDBCUser(user.id().value(), replacedVersion, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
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
