package com.example.notes.storage.mongodb;

import com.example.notes.model.User;
import com.example.notes.storage.StorageConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Document(StorageConstants.USER)
record MongoDBUser(
    @Id UUID uuid,
    @Nullable @Version @Field(StorageConstants.VERSION) Long version,
    @Field(StorageConstants.USERNAME) String username,
    @Indexed(unique = true) @Field(StorageConstants.NORMALIZED_USERNAME) String normalizedUsername,
    @Field(StorageConstants.PASSWORD_HASH) String passwordHash
) {

    static MongoDBUser from(User user) {
        return new MongoDBUser(user.getUUID(), null, user.getUsername(), user.getNormalizedUsername(), user.getPasswordHash());
    }

    User toUser() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new User(this.uuid, storedVersion, this.username, this.passwordHash);
    }
}
