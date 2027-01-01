package com.example.notes.user.storage.mongodb;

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
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Document("user")
record MongoDBUser(
    @Id UUID uuid,
    @Nullable @Version @Field("version") Long version,
    @Field("created_at") Instant createdAt,
    @Field("updated_at") Instant updatedAt,
    @Field("username") String username,
    @Indexed(unique = true) @Field("normalized_username") String normalizedUsername,
    @Field("password_hash") String passwordHash
) {

    static MongoDBUser forInsert(User user, PasswordHash passwordHash) {
        return new MongoDBUser(user.id().value(), null, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
    }

    static MongoDBUser forUpdate(User user, PasswordHash passwordHash) {
        Long replacedVersion = user.version().value();
        return new MongoDBUser(user.id().value(), replacedVersion, user.createdAt().value(), user.updatedAt().value(), user.username().value(), user.normalizedUsername().value(), passwordHash.value());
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
