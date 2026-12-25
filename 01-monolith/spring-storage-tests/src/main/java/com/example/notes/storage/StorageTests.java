package com.example.notes.storage;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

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

public abstract class StorageTests {

    private static final Password PASSWORD = new Password("correct horse");
    private static final PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    private static final NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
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
    private CreateNoteStorage createNoteStorage;

    @Autowired
    private ReadNoteStorage readNoteStorage;

    @Autowired
    private ReadNotesStorage readNotesStorage;

    @Test
    void userIsReadAsItWasCreated() {
        User user = createUser();

        Optional<User> foundById = this.readUserStorage.readById(user.getId());
        Optional<User> foundByUsername = this.readUserStorage.readByNormalizedUsername(user.getNormalizedUsername());
        Optional<PasswordHash> foundPasswordHash = this.readPasswordHashStorage.readByUserId(user.getId());

        assertThat(foundById).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundByUsername).get().usingRecursiveComparison().isEqualTo(user);
        assertThat(foundPasswordHash).contains(PASSWORD_HASH);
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

                Optional<User> found = this.readUserStorage.readById(user.getId());

                assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
            }
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }

    @Test
    void usernameTakenInAnotherCaseIsRejected() {
        User user = createUser();
        Username sameUsername = new Username(user.getNormalizedUsername());
        User sameUser = newUser(sameUsername);

        UserCreation creation = this.createUserStorage.create(sameUser, PASSWORD_HASH);

        assertThat(creation).isEqualTo(UserCreation.USERNAME_TAKEN);
        assertThatThrownBy(() -> this.createUserService.create(sameUsername, PASSWORD)).isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void onlyOneOfTwoSimultaneousUsersIsCreated() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            Username username = uniqueUsername();
            CyclicBarrier barrier = new CyclicBarrier(2);
            Callable<UserCreation> creation = () -> {
                User user = newUser(username);
                barrier.await();
                return this.createUserStorage.create(user, PASSWORD_HASH);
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
    void noteIsReadAsItWasCreated() {
        User creator = createUser();
        Note note = createNote(creator);

        Optional<Note> found = this.readNoteStorage.readById(note.getId());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(note);
    }

    @Test
    void onlyOneOfTwoSimultaneousNotesIsCreated() throws Exception {
        User creator = createUser();
        CreatorId creatorId = creatorId(creator);
        for (int round = 0; round < ROUNDS; round++) {
            NoteId noteId = NoteId.random();
            CyclicBarrier barrier = new CyclicBarrier(2);
            Callable<NoteCreation> creation = () -> {
                Note note = new Note(noteId, CREATED_AT, CONTENT, creatorId);
                barrier.await();
                return this.createNoteStorage.create(note);
            };
            try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
                Future<NoteCreation> first = executor.submit(creation);
                Future<NoteCreation> second = executor.submit(creation);
                List<NoteCreation> creations = List.of(first.get(), second.get());

                assertThat(creations).containsExactlyInAnyOrder(NoteCreation.CREATED, NoteCreation.ID_TAKEN);
            }
        }
    }

    @Test
    void onlyNotesOfTheCreatorAreFound() {
        User creator = createUser();
        User otherUser = createUser();
        Note note = createNote(creator);
        createNote(otherUser);

        CreatorId creatorId = creatorId(creator);
        List<Note> notes = this.readNotesStorage.readByCreatorId(creatorId);

        assertThat(notes).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void creationNeverOverwritesANote() {
        User creator = createUser();
        Note note = createNote(creator);
        NoteContent otherContent = new NoteContent("");
        CreatorId creatorId = creatorId(creator);
        Note sameNote = new Note(note.getId(), CREATED_AT, otherContent, creatorId);

        NoteCreation creation = this.createNoteStorage.create(sameNote);

        List<Note> notes = this.readNotesStorage.readByCreatorId(creatorId);
        assertThat(creation).isEqualTo(NoteCreation.ID_TAKEN);
        assertThat(notes).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    private User createUser() {
        Username username = uniqueUsername();
        User user = newUser(username);
        this.createUserStorage.create(user, PASSWORD_HASH);
        return user;
    }

    private Note createNote(User creator) {
        NoteId noteId = NoteId.random();
        CreatorId creatorId = creatorId(creator);
        Note note = new Note(noteId, CREATED_AT, CONTENT, creatorId);
        this.createNoteStorage.create(note);
        return note;
    }

    private static CreatorId creatorId(User creator) {
        return new CreatorId(creator.getId().value());
    }

    private static User newUser(Username username) {
        UserId userId = UserId.random();
        return new User(userId, CREATED_AT, username);
    }

    private static Username uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return new Username("Bob-" + uniquePart);
    }
}
