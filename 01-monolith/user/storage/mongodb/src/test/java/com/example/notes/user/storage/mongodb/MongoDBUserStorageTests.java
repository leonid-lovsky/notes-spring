package com.example.notes.user.storage.mongodb;

import com.example.notes.core.database.mongodb.MongoDBContainerConfiguration;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@ActiveProfiles({"storage-mongodb", "database-mongodb"})
@Import({MongoDBUserStorage.class, MongoDBContainerConfiguration.class})
class MongoDBUserStorageTests {

    private static final PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));

    @Autowired
    private MongoDBUserStorage userStorage;

    @Autowired
    private MongoOperations mongoOperations;

    @BeforeEach
    void emptyTheCollection() {
        this.mongoOperations.getCollection("user").deleteMany(new Document());
    }

    @Test
    void userIsStoredUnderTheseNames() {
        User user = newUser("Bob");

        this.userStorage.create(user, PASSWORD_HASH);
        Document document = this.mongoOperations.getCollection("user").find(new Document("_id", user.id().value())).first();

        assertThat(document).containsEntry("username", "Bob").containsEntry("normalized_username", "bob").containsEntry("password_hash", "{noop}correct horse");
    }

    @Test
    void usernameIsUniqueInEveryCase() {
        User user = newUser("Bob");
        User sameUser = newUser("BOB");
        this.userStorage.create(user, PASSWORD_HASH);

        boolean taken = this.userStorage.existsByNormalizedUsername(sameUser.normalizedUsername());

        assertThat(taken).isTrue();
        assertThat(this.userStorage.readByNormalizedUsername(sameUser.normalizedUsername())).contains(user);
    }

    @Test
    void deletedUserIsNotRead() {
        User user = newUser("Bob");
        this.userStorage.create(user, PASSWORD_HASH);

        this.userStorage.delete(user.id());

        assertThat(this.userStorage.readById(user.id())).isEmpty();
        assertThat(this.userStorage.readByUserId(user.id())).isEmpty();
    }

    private static User newUser(String username) {
        UserId userId = new UserId(UUID.randomUUID());
        return new User(userId, new Username(username), CREATED_AT);
    }
}
