package com.example.notes.note.storage.jpa;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.domain.NoteVersion;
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
@Table(name = "note")
class JPANote {

    private static final int MILLISECOND_PRECISION = 3;

    @Id
    @Column(name = "uuid", nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false, secondPrecision = MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, secondPrecision = MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = "content", nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @Column(name = "creator_uuid", nullable = false, updatable = false)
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
