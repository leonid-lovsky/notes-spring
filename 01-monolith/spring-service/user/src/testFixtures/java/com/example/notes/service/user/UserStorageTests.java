package com.example.notes.service.user;

import com.example.notes.user.model.values.UserId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public abstract class UserStorageTests {

    private static final Password PASSWORD = new Password("correct horse");
    private static final List<String> TIME_ZONES = List.of("America/New_York", "Asia/Tokyo");
    private static final int ROUNDS = 20;

    @Autowired
    private CreateUserService createUserService;

    @Autowired
    private CreateUserStorage createUserStorage;

    @Autowired
    private ReadUserStorage readUserStorage;

    @Autowired
    private ReadPasswordHashStorage readPasswordHashStorage;

    private TestUsers users;

    @BeforeEach
    void prepareUsers() {
        this.users = new TestUsers(this.createUserStorage);
    }

    @Test
    void userIsReadAsItWasCreated() {
        Entity<User, UserId> user = this.users.createUser();

        Optional<Entity<User, UserId>> foundById = this.readUserStorage.readById(user.id());
        Optional<Entity<User, UserId>> foundByUsername = this.readUserStorage.readByNormalizedUsername(user.attributes().normalizedUsername());
        Optional<PasswordHash> foundPasswordHash = this.readPasswordHashStorage.readByUserId(user.id());

        assertThat(foundById).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundByUsername).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundPasswordHash).contains(UserTestConstants.PASSWORD_HASH);
    }

    @Test
    void timeOfTheServiceIsStoredWithoutLossOfPrecision() {
        Username username = this.users.uniqueUsername();
        Entity<User, UserId> user = this.createUserService.create(username, PASSWORD);

        Optional<Entity<User, UserId>> found = this.readUserStorage.readById(user.id());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
    }

    @Test
    void datesDoNotDependOnTheTimeZone() {
        Entity<User, UserId> user = this.users.createUser();
        TimeZone originalTimeZone = TimeZone.getDefault();
        try {
            for (String timeZoneId : TIME_ZONES) {
                TimeZone timeZone = TimeZone.getTimeZone(timeZoneId);
                TimeZone.setDefault(timeZone);

                Optional<Entity<User, UserId>> found = this.readUserStorage.readById(user.id());

                assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
            }
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }

    @Test
    void usernameTakenInAnotherCaseIsRejected() {
        Entity<User, UserId> user = this.users.createUser();
        Username sameUsername = new Username(user.attributes().normalizedUsername().value());
        Entity<User, UserId> sameUser = this.users.newUser(sameUsername);

        UserCreation creation = this.createUserStorage.create(sameUser, UserTestConstants.PASSWORD_HASH);

        assertThat(creation).isEqualTo(UserCreation.USERNAME_TAKEN);
        assertThatThrownBy(() -> this.createUserService.create(sameUsername, PASSWORD)).isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void onlyOneOfTwoSimultaneousUsersIsCreated() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            Username username = this.users.uniqueUsername();

            TwiceAtOnce<UserCreation> twiceAtOnce = new TwiceAtOnce<>(() -> {
                Entity<User, UserId> user = this.users.newUser(username);
                return this.createUserStorage.create(user, UserTestConstants.PASSWORD_HASH);
            });
            List<UserCreation> creations = twiceAtOnce.outcomes();

            assertThat(creations).containsExactlyInAnyOrder(UserCreation.CREATED, UserCreation.USERNAME_TAKEN);
        }
    }
}
