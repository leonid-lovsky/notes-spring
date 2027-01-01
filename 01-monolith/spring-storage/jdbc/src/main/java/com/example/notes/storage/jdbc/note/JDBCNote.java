package com.example.notes.storage.jdbc.note;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.storage.jdbc.JDBCConstants;
import com.example.notes.note.model.NoteCreatedAt;
import com.example.notes.note.model.NoteUpdatedAt;
import com.example.notes.note.model.NoteVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Table(JDBCConstants.NOTE)
record JDBCNote(
    @Id @Column(JDBCConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JDBCConstants.VERSION) Long version,
    @InsertOnlyProperty @Column(JDBCConstants.CREATED_AT) Instant createdAt,
    @Column(JDBCConstants.UPDATED_AT) Instant updatedAt,
    @Column(JDBCConstants.CONTENT) String content,
    @InsertOnlyProperty @Column(JDBCConstants.CREATOR_UUID) UUID creatorUUID
) {

    static JDBCNote forInsert(Note note) {
        return new JDBCNote(note.id().value(), null, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    static JDBCNote forUpdate(Note note) {
        Long replacedVersion = note.version().value();
        return new JDBCNote(note.id().value(), replacedVersion, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    Note toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        NoteVersion storedVersion = new NoteVersion(versionNumber);
        NoteCreatedAt storedCreatedAt = new NoteCreatedAt(this.createdAt);
        NoteUpdatedAt storedUpdatedAt = new NoteUpdatedAt(this.updatedAt);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUUID);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedContent, creatorId, storedVersion, storedCreatedAt, storedUpdatedAt);
    }
}
