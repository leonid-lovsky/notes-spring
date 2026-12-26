package com.example.notes.storage.jdbc.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.storage.jdbc.JDBCConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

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

    static JDBCUser from(Entity<User, UserId> user, PasswordHash passwordHash) {
        return new JDBCUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.attributes().username().value(), user.attributes().normalizedUsername().value(), passwordHash.value());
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
