package com.example.notes;

import com.example.notes.model.Note;
import com.example.notes.model.User;
import com.example.notes.model.UsernameTakenException;
import com.example.notes.service.UserService;
import com.example.notes.storage.NoteStorage;
import com.example.notes.storage.UserCreation;
import com.example.notes.storage.UserStorage;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StorageTests {

    private static final String PASSWORD = "correct horse";
    private static final String PASSWORD_HASH = "{noop}correct horse";
    private static final String CONTENT = "Купить молоко 😀";
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    private static final List<String> TIME_ZONES = List.of("America/New_York", "Asia/Tokyo");
    private static final int ROUNDS = 20;

    @Autowired
    private UserService userService;

    @Autowired
    private UserStorage userStorage;

    @Autowired
    private NoteStorage noteStorage;

    @Test
    void userIsReadAsItWasCreated() {
        User user = createUser();

        Optional<User> foundByUUID = this.userStorage.findByUUID(user.getUUID());
        Optional<User> foundByUsername = this.userStorage.findByNormalizedUsername(user.getNormalizedUsername());

        assertThat(foundByUUID).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundByUsername).get().usingRecursiveComparison().isEqualTo(user);
    }

    // a date stored in the local time of the JVM is read right in the same time zone, so two others are tried
    @Test
    void datesDoNotDependOnTheTimeZone() {
        User user = createUser();
        TimeZone originalTimeZone = TimeZone.getDefault();
        try {
            for (String timeZoneId : TIME_ZONES) {
                TimeZone timeZone = TimeZone.getTimeZone(timeZoneId);
                TimeZone.setDefault(timeZone);

                Optional<User> found = this.userStorage.findByUUID(user.getUUID());

                assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
            }
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }

    @Test
    void usernameTakenInAnotherCaseIsRejected() {
        User user = createUser();
        String sameUsername = user.getNormalizedUsername();
        User sameUser = newUser(sameUsername);

        UserCreation creation = this.userStorage.create(sameUser);

        assertThat(creation).isEqualTo(UserCreation.USERNAME_TAKEN);
        assertThatThrownBy(() -> this.userService.create(sameUsername, PASSWORD)).isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void onlyOneOfTwoSimultaneousUsersIsCreated() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            String username = uniqueUsername();
            CyclicBarrier barrier = new CyclicBarrier(2);
            Callable<UserCreation> creation = () -> {
                User user = newUser(username);
                barrier.await();
                return this.userStorage.create(user);
            };
            try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
                Future<UserCreation> first = executor.submit(creation);
                Future<UserCreation> second = executor.submit(creation);
                List<UserCreation> creations = List.of(first.get(), second.get());

                assertThat(creations).containsExactlyInAnyOrder(UserCreation.CREATED, UserCreation.USERNAME_TAKEN);
            }
        }
    }

    @Test
    void invalidUserIsNotStored() {
        User invalidUser = newUser("1--Bob-");

        assertThatThrownBy(() -> this.userStorage.create(invalidUser)).isInstanceOf(ConstraintViolationException.class);

        Optional<User> found = this.userStorage.findByUUID(invalidUser.getUUID());
        assertThat(found).isEmpty();
    }

    @Test
    void onlyNotesOfTheCreatorAreFound() {
        User creator = createUser();
        User otherUser = createUser();
        Note note = createNote(creator);
        createNote(otherUser);

        List<Note> notes = this.noteStorage.findByCreatorUUID(creator.getUUID());

        assertThat(notes).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void creationNeverOverwritesANote() {
        User creator = createUser();
        Note note = createNote(creator);
        Note sameNote = new Note(note.getUUID(), CREATED_AT, "", creator.getUUID());

        assertThatThrownBy(() -> this.noteStorage.create(sameNote)).isInstanceOf(DataIntegrityViolationException.class);

        List<Note> notes = this.noteStorage.findByCreatorUUID(creator.getUUID());
        assertThat(notes).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    private User createUser() {
        User user = newUser(uniqueUsername());
        this.userStorage.create(user);
        return user;
    }

    private Note createNote(User creator) {
        UUID noteUUID = UUID.randomUUID();
        Note note = new Note(noteUUID, CREATED_AT, CONTENT, creator.getUUID());
        this.noteStorage.create(note);
        return note;
    }

    private static User newUser(String username) {
        UUID userUUID = UUID.randomUUID();
        return new User(userUUID, CREATED_AT, username, PASSWORD_HASH);
    }

    private static String uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return "Bob-" + uniquePart;
    }
}
