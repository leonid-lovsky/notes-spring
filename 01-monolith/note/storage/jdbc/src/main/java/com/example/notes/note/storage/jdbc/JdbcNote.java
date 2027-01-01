package com.example.notes.note.storage.jdbc;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.core.storage.jdbc.JdbcConstants;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.domain.NoteVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Table(JdbcNoteConstants.NOTE)
record JdbcNote(
    @Id @Column(JdbcConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JdbcConstants.VERSION) Long version,
    @InsertOnlyProperty @Column(JdbcConstants.CREATED_AT) Instant createdAt,
    @Column(JdbcConstants.UPDATED_AT) Instant updatedAt,
    @Column(JdbcNoteConstants.CONTENT) String content,
    @InsertOnlyProperty @Column(JdbcNoteConstants.CREATOR_UUID) UUID creatorUuid
) {

    static JdbcNote forInsert(Note note) {
        return new JdbcNote(note.id().value(), null, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    static JdbcNote forUpdate(Note note) {
        Long replacedVersion = note.version().value();
        return new JdbcNote(note.id().value(), replacedVersion, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    Note toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        NoteVersion storedVersion = new NoteVersion(versionNumber);
        NoteCreatedAt storedCreatedAt = new NoteCreatedAt(this.createdAt);
        NoteUpdatedAt storedUpdatedAt = new NoteUpdatedAt(this.updatedAt);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUuid);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedContent, creatorId, storedVersion, storedCreatedAt, storedUpdatedAt);
    }
}
