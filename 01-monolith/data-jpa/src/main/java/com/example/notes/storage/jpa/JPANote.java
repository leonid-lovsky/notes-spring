package com.example.notes.storage.jpa;

import com.example.notes.model.Note;
import com.example.notes.storage.StorageConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = StorageConstants.NOTE)
class JPANote {

    @Id
    @Column(name = StorageConstants.UUID, nullable = false, updatable = false)
    private UUID uuid;

    // null until the insert, which tells Spring Data that the record is new
    @Nullable
    @Version
    @Column(name = StorageConstants.VERSION, nullable = false)
    private Long version;

    @Column(name = StorageConstants.CONTENT, nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = StorageConstants.CREATOR_UUID, nullable = false, updatable = false)
    private JPAUser creator;

    protected JPANote() {

    }

    static JPANote from(Note note, JPAUser creator) {
        JPANote newNote = new JPANote();
        newNote.uuid = note.getUUID();
        newNote.content = note.getContent();
        newNote.creator = creator;
        return newNote;
    }

    Note toNote() {
        long storedVersion = Objects.requireNonNull(this.version);
        UUID creatorUUID = this.creator.getUuid();
        return new Note(this.uuid, storedVersion, this.content, creatorUUID);
    }
}
