package com.example.notes.user.service.spring;

import com.example.notes.core.service.spring.TwiceAtOnce;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.UpdateUsernameService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.service.VerifyPasswordService;
import com.example.notes.user.service.WrongPasswordException;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UpdateUserStorage;
import com.example.notes.user.storage.UserCreation;
import com.example.notes.user.storage.UserUpdate;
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
    private static final Password OTHER_PASSWORD = new Password("wrong horse");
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

    @Autowired
    private UpdateUserStorage updateUserStorage;

    @Autowired
    private UpdateUsernameService updateUsernameService;

    @Autowired
    private UpdatePasswordService updatePasswordService;

    @Autowired
    private VerifyPasswordService verifyPasswordService;

    @Autowired
    private DeleteUserService deleteUserService;

    private TestUsers users;

    @BeforeEach
    void prepareUsers() {
        this.users = new TestUsers(this.createUserStorage);
    }

    @Test
    void userIsReadAsItWasCreated() {
        User user = this.users.createUser();

        Optional<User> foundById = this.readUserStorage.readById(user.id());
        Optional<User> foundByUsername = this.readUserStorage.readByNormalizedUsername(user.normalizedUsername());
        Optional<PasswordHash> foundPasswordHash = this.readPasswordHashStorage.readByUserId(user.id());

        assertThat(foundById).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundByUsername).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundPasswordHash).contains(TestUsers.PASSWORD_HASH);
    }

    @Test
    void timeOfTheServiceIsStoredWithoutLossOfPrecision() {
        Username username = this.users.uniqueUsername();
        User user = this.createUserService.create(username, PASSWORD);

        Optional<User> found = this.readUserStorage.readById(user.id());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
    }

    @Test
    void datesDoNotDependOnTheTimeZone() {
        User user = this.users.createUser();
        TimeZone originalTimeZone = TimeZone.getDefault();
        try {
            for (String timeZoneId : TIME_ZONES) {
                TimeZone timeZone = TimeZone.getTimeZone(timeZoneId);
                TimeZone.setDefault(timeZone);

                Optional<User> found = this.readUserStorage.readById(user.id());

                assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
            }
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }

    @Test
    void usernameTakenInAnotherCaseIsRejected() {
        User user = this.users.createUser();
        Username sameUsername = new Username(user.normalizedUsername().value());
        User sameUser = this.users.newUser(sameUsername);

        UserCreation creation = this.createUserStorage.create(sameUser, TestUsers.PASSWORD_HASH);

        assertThat(creation).isEqualTo(UserCreation.USERNAME_TAKEN);
        assertThatThrownBy(() -> this.createUserService.create(sameUsername, PASSWORD)).isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void onlyOneOfTwoSimultaneousUsersIsCreated() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            Username username = this.users.uniqueUsername();

            TwiceAtOnce<UserCreation> twiceAtOnce = new TwiceAtOnce<>(() -> {
                User user = this.users.newUser(username);
                return this.createUserStorage.create(user, TestUsers.PASSWORD_HASH);
            });
            List<UserCreation> creations = twiceAtOnce.outcomes();

            assertThat(creations).containsExactlyInAnyOrder(UserCreation.CREATED, UserCreation.USERNAME_TAKEN);
        }
    }

    @Test
    void renamedUserKeepsThePassword() {
        User user = this.createUserService.create(this.users.uniqueUsername(), PASSWORD);
        Username newUsername = this.users.uniqueUsername();

        User renamedUser = this.updateUsernameService.update(user.id(), newUsername).orElseThrow();

        assertThat(renamedUser.username()).isEqualTo(newUsername);
        assertThat(renamedUser.createdAt()).isEqualTo(user.createdAt());
        assertThat(this.readUserStorage.readByNormalizedUsername(user.normalizedUsername())).isEmpty();
        assertThat(this.verifyPasswordService.verify(user.id(), PASSWORD)).isTrue();
    }

    @Test
    void ownUsernameIsChangedInItsCaseOnly() {
        User user = this.users.createUser();
        Username sameUsername = new Username(user.normalizedUsername().value());

        User renamedUser = this.updateUsernameService.update(user.id(), sameUsername).orElseThrow();

        assertThat(renamedUser.username()).isEqualTo(sameUsername);
    }

    @Test
    void usernameOfAnotherUserIsNotTaken() {
        User user = this.users.createUser();
        User otherUser = this.users.createUser();

        assertThatThrownBy(() -> this.updateUsernameService.update(user.id(), otherUser.username())).isInstanceOf(UsernameTakenException.class);

        assertThat(this.readUserStorage.readById(user.id())).get().usingRecursiveComparison().isEqualTo(user);
    }

    @Test
    void passwordIsChangedOnlyWithTheCurrentOne() {
        User user = this.createUserService.create(this.users.uniqueUsername(), PASSWORD);

        assertThatThrownBy(() -> this.updatePasswordService.update(user.id(), OTHER_PASSWORD, OTHER_PASSWORD)).isInstanceOf(WrongPasswordException.class);
        this.updatePasswordService.update(user.id(), PASSWORD, OTHER_PASSWORD);

        assertThat(this.verifyPasswordService.verify(user.id(), PASSWORD)).isFalse();
        assertThat(this.verifyPasswordService.verify(user.id(), OTHER_PASSWORD)).isTrue();
    }

    @Test
    void outdatedUserReplacesNothing() {
        User user = this.users.createUser();
        this.updateUsernameService.update(user.id(), this.users.uniqueUsername());

        UserUpdate update = this.updateUserStorage.update(user, TestUsers.PASSWORD_HASH);

        assertThat(update).isEqualTo(UserUpdate.OUTDATED);
    }

    @Test
    void usernameOfADeletedUserIsFreeAgain() {
        User user = this.users.createUser();

        this.deleteUserService.delete(user.id());
        User newUser = this.createUserService.create(user.username(), PASSWORD);

        assertThat(this.readUserStorage.readById(user.id())).isEmpty();
        assertThat(newUser.id()).isNotEqualTo(user.id());
    }
}
