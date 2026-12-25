package com.example.notes.service.note;

import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.service.user.TestUsers;
import com.example.notes.service.user.TwiceAtOnce;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.storage.CreateUserStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class NoteStorageTests {

    private static final NoteContent OTHER_CONTENT = new NoteContent("");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-20T10:15:30.123Z");
    private static final EntityUpdatedAt NOTE_UPDATED_AT = new EntityUpdatedAt(UPDATED_AT);
    private static final int ROUNDS = 20;

    @Autowired
    private CreateUserStorage createUserStorage;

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

    private TestUsers users;

    private TestNotes notes;

    @BeforeEach
    void prepareUsersAndNotes() {
        this.users = new TestUsers(this.createUserStorage);
        this.notes = new TestNotes(this.createNoteStorage, this.readNoteStorage);
    }

    @Test
    void noteIsReadAsItWasCreated() {
        User creator = this.users.createUser();
        Note note = this.notes.createNote(creator);

        Optional<Note> found = this.readNoteStorage.readById(note.id());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(note);
    }

    @Test
    void onlyOneOfTwoSimultaneousNotesIsCreated() throws Exception {
        User creator = this.users.createUser();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.newNote(creator);

            TwiceAtOnce<NoteCreation> twiceAtOnce = new TwiceAtOnce<>(() -> this.createNoteStorage.create(note));
            List<NoteCreation> creations = twiceAtOnce.outcomes();

            assertThat(creations).containsExactlyInAnyOrder(NoteCreation.CREATED, NoteCreation.ID_TAKEN);
        }
    }

    @Test
    void onlyNotesOfTheCreatorAreFound() {
        User creator = this.users.createUser();
        User otherUser = this.users.createUser();
        Note note = this.notes.createNote(creator);
        this.notes.createNote(otherUser);

        List<Note> found = this.readNotesStorage.readByCreatorId(note.creatorId());

        assertThat(found).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void creationNeverOverwritesANote() {
        User creator = this.users.createUser();
        Note note = this.notes.createNote(creator);
        Note sameNote = new Note(note.id(), note.createdAt(), OTHER_CONTENT, note.creatorId());

        NoteCreation creation = this.createNoteStorage.create(sameNote);

        List<Note> found = this.readNotesStorage.readByCreatorId(note.creatorId());
        assertThat(creation).isEqualTo(NoteCreation.ID_TAKEN);
        assertThat(found).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void noteIsReadAsItWasUpdated() {
        User creator = this.users.createUser();
        Note note = this.notes.createNote(creator);
        Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

        NoteUpdate update = this.updateNoteStorage.update(updatedNote);

        Note storedNote = this.notes.storedNote(note);
        assertThat(update).isEqualTo(NoteUpdate.UPDATED);
        assertThat(storedNote).usingRecursiveComparison().ignoringFields("version").isEqualTo(updatedNote);
        assertThat(storedNote.version().value()).isGreaterThan(note.version().value());
    }

    @Test
    void outdatedNoteReplacesNothing() {
        User creator = this.users.createUser();
        Note note = this.notes.createNote(creator);
        Note newerNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);
        this.updateNoteStorage.update(newerNote);
        Note storedNote = this.notes.storedNote(note);

        NoteUpdate update = this.updateNoteStorage.update(note);

        Note sameNote = this.notes.storedNote(note);
        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(sameNote).usingRecursiveComparison().isEqualTo(storedNote);
    }

    @Test
    void updateNeverCreatesANote() {
        User creator = this.users.createUser();
        Note missingNote = this.notes.newNote(creator);

        NoteUpdate update = this.updateNoteStorage.update(missingNote);

        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(this.readNoteStorage.readById(missingNote.id())).isEmpty();
    }

    @Test
    void onlyOneOfTwoSimultaneousUpdatesIsStored() throws Exception {
        User creator = this.users.createUser();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.createNote(creator);
            Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

            TwiceAtOnce<NoteUpdate> twiceAtOnce = new TwiceAtOnce<>(() -> this.updateNoteStorage.update(updatedNote));
            List<NoteUpdate> updates = twiceAtOnce.outcomes();

            assertThat(updates).containsExactlyInAnyOrder(NoteUpdate.UPDATED, NoteUpdate.OUTDATED);
        }
    }

    @Test
    void onlyTheVersionThatWasSeenIsUpdated() {
        User creator = this.users.createUser();
        Note note = this.notes.createNote(creator);

        UpdateNoteOutcome first = this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, note.creatorId());
        UpdateNoteOutcome second = this.updateNoteService.update(note.id(), note.version(), note.content(), note.creatorId());

        assertThat(first).isEqualTo(UpdateNoteOutcome.UPDATED);
        assertThat(second).isEqualTo(UpdateNoteOutcome.OUTDATED);
        assertThat(this.notes.storedNote(note).content()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void sameTextSentTwiceAtOnceIsSavedOnce() throws Exception {
        User creator = this.users.createUser();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.createNote(creator);

            TwiceAtOnce<UpdateNoteOutcome> twiceAtOnce = new TwiceAtOnce<>(() -> this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, note.creatorId()));
            List<UpdateNoteOutcome> outcomes = twiceAtOnce.outcomes();

            assertThat(outcomes).containsExactly(UpdateNoteOutcome.UPDATED, UpdateNoteOutcome.UPDATED);
            assertThat(this.notes.storedNote(note).content()).isEqualTo(OTHER_CONTENT);
        }
    }

    @Test
    void noteOfAnotherUserIsNotUpdated() {
        User creator = this.users.createUser();
        User otherUser = this.users.createUser();
        Note note = this.notes.createNote(creator);
        NoteCreatorId otherCreatorId = new NoteCreatorId(otherUser.id().value());

        UpdateNoteOutcome outcome = this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, otherCreatorId);

        Note sameNote = this.notes.storedNote(note);
        assertThat(outcome).isEqualTo(UpdateNoteOutcome.NOT_FOUND);
        assertThat(sameNote).usingRecursiveComparison().isEqualTo(note);
    }
}
