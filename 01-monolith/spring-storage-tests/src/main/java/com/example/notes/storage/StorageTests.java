package com.example.notes.storage;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteCreatedAt;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.model.NoteUpdatedAt;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserCreatedAt;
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
    private static final NoteContent OTHER_CONTENT = new NoteContent("");
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-20T10:15:30.123Z");
    private static final UserCreatedAt USER_CREATED_AT = new UserCreatedAt(CREATED_AT);
    private static final NoteCreatedAt NOTE_CREATED_AT = new NoteCreatedAt(CREATED_AT);
    private static final NoteUpdatedAt NOTE_UPDATED_AT = new NoteUpdatedAt(UPDATED_AT);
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

    @Autowired
    private UpdateNoteStorage updateNoteStorage;

    @Autowired
    private UpdateNoteService updateNoteService;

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

    // the time that the service takes must be no more precise than the one that every store keeps
    @Test
    void userOfTheServiceIsReadAsItWasCreated() {
        Username username = uniqueUsername();
        User user = this.createUserService.create(username, PASSWORD);

        Optional<User> found = this.readUserStorage.readById(user.getId());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(user);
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
        Username sameUsername = new Username(user.getNormalizedUsername().value());
        User sameUser = newUser(sameUsername);

        UserCreation creation = this.createUserStorage.create(sameUser, PASSWORD_HASH);

        assertThat(creation).isEqualTo(UserCreation.USERNAME_TAKEN);
        assertThatThrownBy(() -> this.createUserService.create(sameUsername, PASSWORD)).isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void onlyOneOfTwoSimultaneousUsersIsCreated() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            Username username = uniqueUsername();

            List<UserCreation> creations = twiceAtOnce(() -> {
                User user = newUser(username);
                return this.createUserStorage.create(user, PASSWORD_HASH);
            });

            assertThat(creations).containsExactlyInAnyOrder(UserCreation.CREATED, UserCreation.USERNAME_TAKEN);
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
            NoteId noteId = randomNoteId();
            Note note = new Note(noteId, NOTE_CREATED_AT, CONTENT, creatorId);

            List<NoteCreation> creations = twiceAtOnce(() -> this.createNoteStorage.create(note));

            assertThat(creations).containsExactlyInAnyOrder(NoteCreation.CREATED, NoteCreation.ID_TAKEN);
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
        CreatorId creatorId = creatorId(creator);
        Note sameNote = new Note(note.getId(), NOTE_CREATED_AT, OTHER_CONTENT, creatorId);

        NoteCreation creation = this.createNoteStorage.create(sameNote);

        List<Note> notes = this.readNotesStorage.readByCreatorId(creatorId);
        assertThat(creation).isEqualTo(NoteCreation.ID_TAKEN);
        assertThat(notes).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void noteIsReadAsItWasUpdated() {
        User creator = createUser();
        Note note = createNote(creator);
        Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

        NoteUpdate update = this.updateNoteStorage.update(updatedNote);

        Note storedNote = storedNote(note);
        assertThat(update).isEqualTo(NoteUpdate.UPDATED);
        assertThat(storedNote).usingRecursiveComparison().ignoringFields("version").isEqualTo(updatedNote);
        assertThat(storedNote.getVersion().value()).isGreaterThan(note.getVersion().value());
    }

    @Test
    void outdatedNoteReplacesNothing() {
        User creator = createUser();
        Note note = createNote(creator);
        Note newerNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);
        this.updateNoteStorage.update(newerNote);
        Note storedNote = storedNote(note);

        NoteUpdate update = this.updateNoteStorage.update(note);

        Note sameNote = storedNote(note);
        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(sameNote).usingRecursiveComparison().isEqualTo(storedNote);
    }

    @Test
    void updateNeverCreatesANote() {
        User creator = createUser();
        NoteId noteId = randomNoteId();
        CreatorId creatorId = creatorId(creator);
        Note missingNote = new Note(noteId, NOTE_CREATED_AT, CONTENT, creatorId);

        NoteUpdate update = this.updateNoteStorage.update(missingNote);

        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(this.readNoteStorage.readById(noteId)).isEmpty();
    }

    @Test
    void onlyOneOfTwoSimultaneousUpdatesIsStored() throws Exception {
        User creator = createUser();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = createNote(creator);
            Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

            List<NoteUpdate> updates = twiceAtOnce(() -> this.updateNoteStorage.update(updatedNote));

            assertThat(updates).containsExactlyInAnyOrder(NoteUpdate.UPDATED, NoteUpdate.OUTDATED);
        }
    }

    @Test
    void onlyTheVersionThatWasSeenIsUpdated() {
        User creator = createUser();
        Note note = createNote(creator);
        CreatorId creatorId = creatorId(creator);

        UpdateNoteOutcome first = this.updateNoteService.update(note.getId(), note.getVersion(), OTHER_CONTENT, creatorId);
        UpdateNoteOutcome second = this.updateNoteService.update(note.getId(), note.getVersion(), CONTENT, creatorId);

        assertThat(first).isEqualTo(UpdateNoteOutcome.UPDATED);
        assertThat(second).isEqualTo(UpdateNoteOutcome.OUTDATED);
        assertThat(storedNote(note).getContent()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void sameTextSentTwiceAtOnceIsSavedOnce() throws Exception {
        User creator = createUser();
        CreatorId creatorId = creatorId(creator);
        for (int round = 0; round < ROUNDS; round++) {
            Note note = createNote(creator);

            List<UpdateNoteOutcome> outcomes = twiceAtOnce(() -> this.updateNoteService.update(note.getId(), note.getVersion(), OTHER_CONTENT, creatorId));

            assertThat(outcomes).containsExactly(UpdateNoteOutcome.UPDATED, UpdateNoteOutcome.UPDATED);
            assertThat(storedNote(note).getContent()).isEqualTo(OTHER_CONTENT);
        }
    }

    @Test
    void noteOfAnotherUserIsNotUpdated() {
        User creator = createUser();
        User otherUser = createUser();
        Note note = createNote(creator);
        CreatorId otherCreatorId = creatorId(otherUser);

        UpdateNoteOutcome outcome = this.updateNoteService.update(note.getId(), note.getVersion(), OTHER_CONTENT, otherCreatorId);

        Note sameNote = storedNote(note);
        assertThat(outcome).isEqualTo(UpdateNoteOutcome.NOT_FOUND);
        assertThat(sameNote).usingRecursiveComparison().isEqualTo(note);
    }

    private Note storedNote(Note note) {
        return this.readNoteStorage.readById(note.getId()).orElseThrow();
    }

    private static <T> List<T> twiceAtOnce(Callable<T> action) throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(2);
        Callable<T> actionAtTheBarrier = () -> {
            barrier.await();
            return action.call();
        };
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<T> first = executor.submit(actionAtTheBarrier);
            Future<T> second = executor.submit(actionAtTheBarrier);
            return List.of(first.get(), second.get());
        }
    }

    private User createUser() {
        Username username = uniqueUsername();
        User user = newUser(username);
        this.createUserStorage.create(user, PASSWORD_HASH);
        return user;
    }

    private Note createNote(User creator) {
        NoteId noteId = randomNoteId();
        CreatorId creatorId = creatorId(creator);
        Note note = new Note(noteId, NOTE_CREATED_AT, CONTENT, creatorId);
        this.createNoteStorage.create(note);
        return note;
    }

    private static NoteId randomNoteId() {
        UUID noteUUID = UUID.randomUUID();
        return new NoteId(noteUUID);
    }

    private static CreatorId creatorId(User creator) {
        return new CreatorId(creator.getId().value());
    }

    private static User newUser(Username username) {
        UUID userUUID = UUID.randomUUID();
        UserId userId = new UserId(userUUID);
        return new User(userId, USER_CREATED_AT, username);
    }

    private static Username uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return new Username("Bob-" + uniquePart);
    }
}
