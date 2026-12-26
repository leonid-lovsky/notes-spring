package com.example.notes.storage.jdbc.note;

import com.example.notes.common.model.Entity;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.storage.jdbc.JDBCConstants;
import com.example.notes.common.model.EntityCreatedAt;
import com.example.notes.common.model.EntityUpdatedAt;
import com.example.notes.common.model.EntityVersion;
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

    static JDBCNote forInsert(Entity<Note, NoteId> note) {
        return new JDBCNote(note.id().value(), null, note.createdAt().value(), note.updatedAt().value(), note.attributes().content().value(), note.attributes().creatorId().value());
    }

    static JDBCNote forUpdate(Entity<Note, NoteId> note) {
        Long replacedVersion = note.version().value();
        return new JDBCNote(note.id().value(), replacedVersion, note.createdAt().value(), note.updatedAt().value(), note.attributes().content().value(), note.attributes().creatorId().value());
    }

    Entity<Note, NoteId> toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        EntityVersion storedVersion = new EntityVersion(versionNumber);
        EntityCreatedAt storedCreatedAt = new EntityCreatedAt(this.createdAt);
        EntityUpdatedAt storedUpdatedAt = new EntityUpdatedAt(this.updatedAt);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUUID);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        Note storedAttributes = new Note(storedContent, creatorId);
        return new Entity<>(storedId, storedAttributes, storedVersion, storedCreatedAt, storedUpdatedAt);
    }
}
