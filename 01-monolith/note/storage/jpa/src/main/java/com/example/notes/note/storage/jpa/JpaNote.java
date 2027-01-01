package com.example.notes.note.storage.jpa;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.core.storage.jpa.JpaConstants;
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
@Table(name = JpaNoteConstants.NOTE)
class JpaNote {

    @Id
    @Column(name = JpaConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    @Nullable
    @Version
    @Column(name = JpaConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JpaConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JpaConstants.MILLISECOND_PRECISION)
    private Instant createdAt;

    @Column(name = JpaConstants.UPDATED_AT, nullable = false, secondPrecision = JpaConstants.MILLISECOND_PRECISION)
    private Instant updatedAt;

    @Column(name = JpaNoteConstants.CONTENT, nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @Column(name = JpaNoteConstants.CREATOR_UUID, nullable = false, updatable = false)
    private UUID creatorUuid;

    protected JpaNote() {

    }

    static JpaNote forInsert(Note note) {
        JpaNote mappedNote = new JpaNote();
        mappedNote.uuid = note.id().value();
        mappedNote.createdAt = note.createdAt().value();
        mappedNote.updatedAt = note.updatedAt().value();
        mappedNote.content = note.content().value();
        mappedNote.creatorUuid = note.creatorId().value();
        return mappedNote;
    }

    static JpaNote forUpdate(Note note) {
        JpaNote mappedNote = forInsert(note);
        mappedNote.version = note.version().value();
        return mappedNote;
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
