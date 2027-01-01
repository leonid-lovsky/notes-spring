package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringJUnitConfig({SpringUpdateNoteService.class, SpringReadNoteService.class, SpringCreateNoteService.class, SpringCreateNoteWithNewIdService.class})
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

    @MockitoBean
    private CreateNoteStorage createNoteStorage;

    @MockitoBean
    private ReadNoteStorage readNoteStorage;

    @MockitoBean
    private UpdateNoteStorage updateNoteStorage;

    @TestBean
    @SuppressWarnings({"NullAway.Init", "unused"})
    private InstantSource instantSource;

    @TestBean
    @SuppressWarnings({"NullAway.Init", "unused"})
    private IdGenerator idGenerator;

    SpringUpdateNoteServiceTests(UpdateNoteService updateNoteService) {
        this.updateNoteService = updateNoteService;
    }

    static InstantSource instantSource() {
        return InstantSource.fixed(NOW);
    }

    static IdGenerator idGenerator() {
        return () -> NEW_ID;
    }

    @Test
    void noteIsUpdatedAtThisMoment() {
        given(this.readNoteStorage.readById(NOTE_ID)).willReturn(Optional.of(NOTE));
        given(this.updateNoteStorage.update(any())).willReturn(NoteUpdate.UPDATED);

        this.updateNoteService.update(NOTE_ID, NOTE.version(), OTHER_CONTENT, CREATOR_ID);

        ArgumentCaptor<Note> updatedNote = ArgumentCaptor.forClass(Note.class);
        verify(this.updateNoteStorage).update(updatedNote.capture());
        assertThat(updatedNote.getValue().content()).isEqualTo(OTHER_CONTENT);
        assertThat(updatedNote.getValue().updatedAt().value()).isEqualTo(NOW);
    }

    @Test
    void outdatedEditBecomesANoteOfItsOwn() {
        given(this.readNoteStorage.readById(NOTE_ID)).willReturn(Optional.of(NOTE));
        given(this.createNoteStorage.create(any())).willReturn(NoteCreation.CREATED);

        Note savedNote = this.updateNoteService.update(NOTE_ID, OLDER_VERSION, OTHER_CONTENT, CREATOR_ID).orElseThrow();

        assertThat(savedNote.id().value()).isEqualTo(NEW_ID);
        assertThat(savedNote.content()).isEqualTo(OTHER_CONTENT);
        verify(this.updateNoteStorage, never()).update(any());
    }

    @Test
    void sameTextSentAgainChangesNothing() {
        given(this.readNoteStorage.readById(NOTE_ID)).willReturn(Optional.of(NOTE));

        Optional<Note> savedNote = this.updateNoteService.update(NOTE_ID, OLDER_VERSION, CONTENT, CREATOR_ID);

        assertThat(savedNote).contains(NOTE);
        verify(this.updateNoteStorage, never()).update(any());
        verify(this.createNoteStorage, never()).create(any());
    }
}
