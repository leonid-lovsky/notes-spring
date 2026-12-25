package com.example.notes.storage.jpa;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    // null until the insert, which tells Spring Data that the record is new
    @Nullable
    @Version
    @Column(name = JPAConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = JPAConstants.CREATED_AT, nullable = false, updatable = false, secondPrecision = JPAConstants.DATE_PRECISION)
    private Instant createdAt;

    @Column(name = JPAConstants.UPDATED_AT, nullable = false, secondPrecision = JPAConstants.DATE_PRECISION)
    private Instant updatedAt;

    @Column(name = JPAConstants.CONTENT, nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = JPAConstants.CREATOR_UUID, nullable = false, updatable = false)
    private JPAUser creator;

    protected JPANote() {

    }

    static JPANote forInsert(Note note, JPAUser creator) {
        return from(note, null, creator);
    }

    // the version tells the update which stored one it may replace
    static JPANote forUpdate(Note note, JPAUser creator) {
        return from(note, note.getVersion(), creator);
    }

    private static JPANote from(Note note, @Nullable Long version, JPAUser creator) {
        JPANote mappedNote = new JPANote();
        mappedNote.uuid = note.getId().value();
        mappedNote.version = version;
        mappedNote.createdAt = note.getCreatedAt();
        mappedNote.updatedAt = note.getUpdatedAt();
        mappedNote.content = note.getContent().value();
        mappedNote.creator = creator;
        return mappedNote;
    }

    Note toNote() {
        long storedVersion = Objects.requireNonNull(this.version);
        CreatorId creatorId = new CreatorId(this.creator.getUuid());
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedVersion, this.createdAt, this.updatedAt, storedContent, creatorId);
    }
}
