package com.example.notes.storage.mongodb.user;

import com.example.notes.user.model.value.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.value.UserCreatedAt;
import com.example.notes.user.model.value.UserId;
import com.example.notes.user.model.value.UserUpdatedAt;
import com.example.notes.user.model.value.UserVersion;
import com.example.notes.user.model.value.Username;
import com.example.notes.storage.mongodb.MongoDBConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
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

    static MongoDBUser from(User user, PasswordHash passwordHash) {
        return new MongoDBUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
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
