package com.example.notes.note.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

@SuppressWarnings("ClassCanBeRecord")
public final class Note {

    private final NoteId id;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final NoteContent content;
    private final CreatorId creatorId;

    public Note(NoteId id, Instant createdAt, NoteContent content, CreatorId creatorId) {
        this(id, NoteConstants.INITIAL_VERSION, createdAt, createdAt, content, creatorId);
    }

    public Note(NoteId id, long version, Instant createdAt, Instant updatedAt, NoteContent content, CreatorId creatorId) {
        this.id = Objects.requireNonNull(id, NoteConstants.ID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, NoteConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, NoteConstants.UPDATED_AT_NULL_MESSAGE);
        this.content = Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        this.creatorId = Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public NoteId getId() {
        return this.id;
    }

    public long getVersion() {
        return this.version;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public NoteContent getContent() {
        return this.content;
    }

    public CreatorId getCreatorId() {
        return this.creatorId;
    }

    // the version stays the one that was read, because only the storage increases it
    public Note withContent(NoteContent newContent, Instant changedAt) {
        return new Note(this.id, this.version, this.createdAt, changedAt, newContent, this.creatorId);
    }

    // an entity is the same one while its identifier is the same, whatever its other data
    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof Note otherNote && this.id.equals(otherNote.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
