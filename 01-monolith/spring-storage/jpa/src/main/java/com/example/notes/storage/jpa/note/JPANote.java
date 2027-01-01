package com.example.notes.storage.jpa.note;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.storage.jpa.JPAConstants;
import com.example.notes.note.model.NoteCreatedAt;
import com.example.notes.note.model.NoteUpdatedAt;
import com.example.notes.note.model.NoteVersion;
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
        JPANote mappedNote = new JPANote();
        mappedNote.uuid = note.id().value();
        mappedNote.createdAt = note.createdAt().value();
        mappedNote.updatedAt = note.updatedAt().value();
        mappedNote.content = note.content().value();
        mappedNote.creatorUUID = note.creatorId().value();
        return mappedNote;
    }

    static JPANote forUpdate(Note note) {
        JPANote mappedNote = forInsert(note);
        mappedNote.version = note.version().value();
        return mappedNote;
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
