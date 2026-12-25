package com.example.notes.storage.jpa.note;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.storage.jpa.JPAConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = JPAConstants.NOTE)
class JPANote {

    @Id
    @Column(name = JPAConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = JPAConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JPAConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JPAConstants.MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = JPAConstants.UPDATED_AT, nullable = false, secondPrecision = JPAConstants.MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = JPAConstants.CONTENT, nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @Column(name = JPAConstants.CREATOR_UUID, nullable = false, updatable = false)
    private UUID creatorUUID;

    protected JPANote() {

    }

    static JPANote forInsert(Note note) {
        return from(note, null);
    }

    static JPANote forUpdate(Note note) {
        Long replacedVersion = note.version().value();
        return from(note, replacedVersion);
    }

    private static JPANote from(Note note, @Nullable Long version) {
        JPANote mappedNote = new JPANote();
        mappedNote.uuid = note.id().value();
        mappedNote.version = version;
        mappedNote.createdAt = note.createdAt().value();
        mappedNote.updatedAt = note.updatedAt().value();
        mappedNote.content = note.content().value();
        mappedNote.creatorUUID = note.creatorId().value();
        return mappedNote;
    }

    Note toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        EntityVersion storedVersion = new EntityVersion(versionNumber);
        EntityCreatedAt storedCreatedAt = new EntityCreatedAt(this.createdAt);
        EntityUpdatedAt storedUpdatedAt = new EntityUpdatedAt(this.updatedAt);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUUID);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedVersion, storedCreatedAt, storedUpdatedAt, storedContent, creatorId);
    }
}
