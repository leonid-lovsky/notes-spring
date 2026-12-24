package com.example.notes.note;

import com.example.notes.record.RecordConstants;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Note {

    private final UUID uuid;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final NoteContent content;
    private final UUID creatorUUID;

    public Note(UUID uuid, Instant createdAt, NoteContent content, UUID creatorUUID) {
        this(uuid, RecordConstants.INITIAL_VERSION, createdAt, createdAt, content, creatorUUID);
    }

    public Note(UUID uuid, long version, Instant createdAt, Instant updatedAt, NoteContent content, UUID creatorUUID) {
        this.uuid = Objects.requireNonNull(uuid, RecordConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, RecordConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, RecordConstants.UPDATED_AT_NULL_MESSAGE);
        this.content = Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        this.creatorUUID = Objects.requireNonNull(creatorUUID, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public UUID getUUID() {
        return this.uuid;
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

    public UUID getCreatorUUID() {
        return this.creatorUUID;
    }
}
