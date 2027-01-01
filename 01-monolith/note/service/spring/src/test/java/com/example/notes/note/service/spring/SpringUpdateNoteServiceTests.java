package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;
import com.example.notes.note.service.UpdateNoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig({InMemoryNoteStorage.class, SpringUpdateNoteService.class, SpringReadNoteService.class, SpringCreateNoteService.class, SpringCreateNoteWithNewIdService.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class SpringUpdateNoteServiceTests {

    private static final Instant CREATED = Instant.parse("2026-12-19T10:15:30.123Z");
    private static final Instant NOW = Instant.parse("2026-12-20T10:15:30.123Z");
    private static final UUID NEW_ID = UUID.fromString("c2a7e5d4-9b38-4f61-a0c2-1d3e5f7a9b8c");
    private static final NoteId NOTE_ID = new NoteId(UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19"));
    private static final NoteCreatorId CREATOR_ID = NoteCreatorId.parse("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10");
    private static final NoteContent CONTENT = new NoteContent("Buy milk");
    private static final NoteContent OTHER_CONTENT = new NoteContent("Buy bread");
    private static final NoteVersion OLDER_VERSION = new NoteVersion(-1L);
    private static final Note NOTE = new Note(NOTE_ID, CONTENT, CREATOR_ID, new NoteCreatedAt(CREATED));

    private final UpdateNoteService updateNoteService;
    private final InMemoryNoteStorage noteStorage;

    @TestBean
    @SuppressWarnings({"NullAway.Init", "unused"})
    private InstantSource instantSource;

    @TestBean
    @SuppressWarnings({"NullAway.Init", "unused"})
    private IdGenerator idGenerator;

    SpringUpdateNoteServiceTests(UpdateNoteService updateNoteService, InMemoryNoteStorage noteStorage) {
        this.updateNoteService = updateNoteService;
        this.noteStorage = noteStorage;
    }

    static InstantSource instantSource() {
        return InstantSource.fixed(NOW);
    }

    static IdGenerator idGenerator() {
        return () -> NEW_ID;
    }

    @BeforeEach
    void storeOnlyTheNote() {
        this.noteStorage.deleteByCreatorId(CREATOR_ID);
        this.noteStorage.create(NOTE);
    }

    @Test
    void noteIsUpdatedAtThisMoment() {
        this.updateNoteService.update(NOTE_ID, NOTE.version(), OTHER_CONTENT, CREATOR_ID);

        Note storedNote = this.noteStorage.readById(NOTE_ID).orElseThrow();
        assertThat(storedNote.content()).isEqualTo(OTHER_CONTENT);
        assertThat(storedNote.updatedAt().value()).isEqualTo(NOW);
    }

    @Test
    void outdatedEditBecomesANoteOfItsOwn() {
        Note savedNote = this.updateNoteService.update(NOTE_ID, OLDER_VERSION, OTHER_CONTENT, CREATOR_ID).orElseThrow();

        Note storedNote = this.noteStorage.readById(NOTE_ID).orElseThrow();
        assertThat(savedNote.id().value()).isEqualTo(NEW_ID);
        assertThat(savedNote.content()).isEqualTo(OTHER_CONTENT);
        assertThat(storedNote).usingRecursiveComparison().isEqualTo(NOTE);
    }

    @Test
    void sameTextSentAgainChangesNothing() {
        Optional<Note> savedNote = this.updateNoteService.update(NOTE_ID, OLDER_VERSION, CONTENT, CREATOR_ID);

        assertThat(savedNote).contains(NOTE);
        assertThat(this.noteStorage.readByCreatorId(CREATOR_ID)).usingRecursiveFieldByFieldElementComparator().containsExactly(NOTE);
    }
}
