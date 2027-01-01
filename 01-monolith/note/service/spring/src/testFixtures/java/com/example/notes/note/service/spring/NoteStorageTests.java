package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.core.service.spring.TwiceAtOnce;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.DeleteNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.user.service.CreateUserService;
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
    private static final NoteUpdatedAt NOTE_UPDATED_AT = new NoteUpdatedAt(UPDATED_AT);
    private static final int ROUNDS = 20;

    @Autowired
    private CreateNoteStorage createNoteStorage;

    @Autowired
    private ReadNoteStorage readNoteStorage;

    @Autowired
    private ReadNotesStorage readNotesStorage;

    @Autowired
    private UpdateNoteStorage updateNoteStorage;

    @Autowired
    private DeleteNoteStorage deleteNoteStorage;

    @Autowired
    private UpdateNoteService updateNoteService;

    @Autowired
    private DeleteNoteService deleteNoteService;

    private TestNoteCreators creators;

    private TestNotes notes;

    @BeforeEach
    void prepareCreatorsAndNotes(@Autowired CreateUserService createUserService) {
        this.creators = new TestNoteCreators(createUserService);
        this.notes = new TestNotes(this.createNoteStorage, this.readNoteStorage);
    }

    @Test
    void noteIsReadAsItWasCreated() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);

        Optional<Note> found = this.readNoteStorage.readById(note.id());

        assertThat(found).get().usingRecursiveComparison().isEqualTo(note);
    }

    @Test
    void onlyOneOfTwoSimultaneousNotesIsCreated() throws Exception {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.newNote(creatorId);

            TwiceAtOnce<NoteCreation> twiceAtOnce = new TwiceAtOnce<>(() -> this.createNoteStorage.create(note));
            List<NoteCreation> creations = twiceAtOnce.outcomes();

            assertThat(creations).containsExactlyInAnyOrder(NoteCreation.CREATED, NoteCreation.ID_TAKEN);
        }
    }

    @Test
    void onlyNotesOfTheCreatorAreFound() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        NoteCreatorId otherCreatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
        this.notes.createNote(otherCreatorId);

        List<Note> found = this.readNotesStorage.readByCreatorId(note.creatorId());

        assertThat(found).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void creationNeverOverwritesANote() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
        Note sameNote = new Note(note.id(), OTHER_CONTENT, note.creatorId(), note.createdAt());

        NoteCreation creation = this.createNoteStorage.create(sameNote);

        List<Note> found = this.readNotesStorage.readByCreatorId(note.creatorId());
        assertThat(creation).isEqualTo(NoteCreation.ID_TAKEN);
        assertThat(found).usingRecursiveFieldByFieldElementComparator().containsExactly(note);
    }

    @Test
    void noteIsReadAsItWasUpdated() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
        Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

        NoteUpdate update = this.updateNoteStorage.update(updatedNote);

        Note storedNote = this.notes.storedNote(note);
        assertThat(update).isEqualTo(NoteUpdate.UPDATED);
        assertThat(storedNote).usingRecursiveComparison().ignoringFields("version").isEqualTo(updatedNote);
        assertThat(storedNote.version().value()).isGreaterThan(note.version().value());
    }

    @Test
    void outdatedNoteReplacesNothing() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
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
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note missingNote = this.notes.newNote(creatorId);

        NoteUpdate update = this.updateNoteStorage.update(missingNote);

        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(this.readNoteStorage.readById(missingNote.id())).isEmpty();
    }

    @Test
    void onlyOneOfTwoSimultaneousUpdatesIsStored() throws Exception {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.createNote(creatorId);
            Note updatedNote = note.withContent(OTHER_CONTENT, NOTE_UPDATED_AT);

            TwiceAtOnce<NoteUpdate> twiceAtOnce = new TwiceAtOnce<>(() -> this.updateNoteStorage.update(updatedNote));
            List<NoteUpdate> updates = twiceAtOnce.outcomes();

            assertThat(updates).containsExactlyInAnyOrder(NoteUpdate.UPDATED, NoteUpdate.OUTDATED);
        }
    }

    @Test
    void onlyTheVersionThatWasSeenIsUpdated() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);

        Note first = this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, note.creatorId()).orElseThrow();
        Note second = this.updateNoteService.update(note.id(), note.version(), note.content(), note.creatorId()).orElseThrow();

        assertThat(first.id()).isEqualTo(note.id());
        assertThat(first.version()).isEqualTo(this.notes.storedNote(note).version());
        assertThat(second.id()).isNotEqualTo(note.id());
        assertThat(this.notes.storedNote(second).content()).isEqualTo(note.content());
        assertThat(this.notes.storedNote(note).content()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void sameTextSentTwiceAtOnceIsSavedOnce() throws Exception {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.createNote(creatorId);

            TwiceAtOnce<Optional<Note>> twiceAtOnce = new TwiceAtOnce<>(() -> this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, note.creatorId()));
            List<Optional<Note>> savedNotes = twiceAtOnce.outcomes();

            assertThat(savedNotes).containsExactly(Optional.of(note), Optional.of(note));
            assertThat(this.notes.storedNote(note).content()).isEqualTo(OTHER_CONTENT);
        }
    }

    @Test
    void noteOfAnotherUserIsNotUpdated() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        NoteCreatorId otherCreatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);

        Optional<Note> savedNote = this.updateNoteService.update(note.id(), note.version(), OTHER_CONTENT, otherCreatorId);

        Note sameNote = this.notes.storedNote(note);
        assertThat(savedNote).isEmpty();
        assertThat(sameNote).usingRecursiveComparison().isEqualTo(note);
    }

    @Test
    void onlyTheDeletedNoteIsGone() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
        Note otherNote = this.notes.createNote(creatorId);

        this.deleteNoteStorage.delete(note.id());

        assertThat(this.readNotesStorage.readByCreatorId(creatorId)).containsExactly(otherNote);
    }

    @Test
    void noteDeletedTwiceAtOnceIsGone() throws Exception {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        for (int round = 0; round < ROUNDS; round++) {
            Note note = this.notes.createNote(creatorId);

            TwiceAtOnce<Optional<Note>> twiceAtOnce = new TwiceAtOnce<>(() -> this.deleteNoteService.delete(note.id(), creatorId));
            twiceAtOnce.outcomes();

            assertThat(this.readNoteStorage.readById(note.id())).isEmpty();
        }
    }

    @Test
    void deletedNoteIsNotCreatedAgainByAnUpdate() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);
        this.deleteNoteService.delete(note.id(), creatorId);

        NoteUpdate update = this.updateNoteStorage.update(note);

        assertThat(update).isEqualTo(NoteUpdate.OUTDATED);
        assertThat(this.readNoteStorage.readById(note.id())).isEmpty();
    }

    @Test
    void noteOfAnotherUserIsNotDeleted() {
        NoteCreatorId creatorId = this.creators.newCreatorId();
        NoteCreatorId otherCreatorId = this.creators.newCreatorId();
        Note note = this.notes.createNote(creatorId);

        Optional<Note> deletedNote = this.deleteNoteService.delete(note.id(), otherCreatorId);

        assertThat(deletedNote).isEmpty();
        assertThat(this.readNoteStorage.readById(note.id())).contains(note);
    }
}
