package com.example.notes.storage.jdbc.note;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteCreatedAt;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteUpdatedAt;
import com.example.notes.note.model.value.NoteVersion;
import com.example.notes.storage.jdbc.JDBCConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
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
        return from(note, null);
    }

    // the version tells the update which stored one it may replace
    static JDBCNote forUpdate(Note note) {
        return from(note, note.version().value());
    }

    private static JDBCNote from(Note note, @Nullable Long version) {
        return new JDBCNote(note.id().value(), version, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    Note toNote() {
        long versionNumber = Objects.requireNonNull(this.version);
        NoteVersion storedVersion = new NoteVersion(versionNumber);
        NoteCreatedAt storedCreatedAt = new NoteCreatedAt(this.createdAt);
        NoteUpdatedAt storedUpdatedAt = new NoteUpdatedAt(this.updatedAt);
        CreatorId creatorId = new CreatorId(this.creatorUUID);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedVersion, storedCreatedAt, storedUpdatedAt, storedContent, creatorId);
    }
}
