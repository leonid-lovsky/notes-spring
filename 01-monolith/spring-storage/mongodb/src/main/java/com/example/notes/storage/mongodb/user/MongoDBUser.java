package com.example.notes.storage.mongodb.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.storage.mongodb.MongoDBConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Document(MongoDBConstants.USER)
record MongoDBUser(
    @Id UUID uuid,
    @Nullable @Version @Field(MongoDBConstants.VERSION) Long version,
    @Field(MongoDBConstants.CREATED_AT) Instant createdAt,
    @Field(MongoDBConstants.UPDATED_AT) Instant updatedAt,
    @Field(MongoDBConstants.USERNAME) String username,
    @Indexed(unique = true) @Field(MongoDBConstants.NORMALIZED_USERNAME) String normalizedUsername,
    @Field(MongoDBConstants.PASSWORD_HASH) String passwordHash
) {

    static MongoDBUser from(Entity<User, UserId> user, PasswordHash passwordHash) {
        return new MongoDBUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.attributes().username().value(), user.attributes().normalizedUsername().value(), passwordHash.value());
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
