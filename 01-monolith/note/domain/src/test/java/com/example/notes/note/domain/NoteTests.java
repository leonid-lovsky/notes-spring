package com.example.notes.note.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NoteTests {

    private static final Instant CREATED = Instant.parse("2026-12-19T10:15:30.123Z");
    private static final NoteId NOTE_ID = new NoteId(UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19"));
    private static final NoteCreatorId CREATOR_ID = new NoteCreatorId(UUID.fromString("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10"));
    private static final Note NOTE = new Note(NOTE_ID, new NoteContent("Buy milk"), CREATOR_ID, new NoteCreatedAt(CREATED));

    @Test
    void changedNoteStaysTheSameNoteOfTheSameCreator() {
        NoteUpdatedAt updatedAt = new NoteUpdatedAt(CREATED.plusSeconds(1));
        NoteContent newContent = new NoteContent("Buy bread");

        Note changedNote = NOTE.withContent(newContent, updatedAt);

        assertThat(changedNote).isEqualTo(NOTE);
        assertThat(changedNote.content()).isEqualTo(newContent);
        assertThat(changedNote.creatorId()).isEqualTo(CREATOR_ID);
        assertThat(changedNote.updatedAt()).isEqualTo(updatedAt);
        assertThat(NOTE.content()).isEqualTo(new NoteContent("Buy milk"));
    }

    @Test
    void clockSetBackDoesNotTurnBackTheDate() {
        NoteUpdatedAt earlier = new NoteUpdatedAt(CREATED.minusSeconds(1));

        Note changedNote = NOTE.withContent(NOTE.content(), earlier);

        assertThat(changedNote.updatedAt()).isEqualTo(NOTE.updatedAt());
    }

    @Test
    void noteIsNotUpdatedBeforeItsCreation() {
        NoteUpdatedAt earlier = new NoteUpdatedAt(CREATED.minusSeconds(1));

        assertThatThrownBy(() -> new Note(NOTE_ID, NOTE.content(), CREATOR_ID, NOTE.version(), NOTE.createdAt(), earlier)).isInstanceOf(IllegalArgumentException.class);
    }
}
