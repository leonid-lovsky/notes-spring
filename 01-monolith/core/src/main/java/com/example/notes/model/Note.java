package com.example.notes.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Note {

    private final UUID uuid;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final String content;
    private final UUID creatorUUID;

    public Note(UUID uuid, Instant createdAt, String content, UUID creatorUUID) {
        this(uuid, ModelConstants.INITIAL_VERSION, createdAt, createdAt, content, creatorUUID);
    }

    public Note(UUID uuid, long version, Instant createdAt, Instant updatedAt, String content, UUID creatorUUID) {
        this.uuid = Objects.requireNonNull(uuid, ModelConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, ModelConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, ModelConstants.UPDATED_AT_NULL_MESSAGE);
        this.content = Objects.requireNonNull(content, ModelConstants.NOTE_CONTENT_NULL_MESSAGE);
        this.creatorUUID = Objects.requireNonNull(creatorUUID, ModelConstants.NOTE_CREATOR_NULL_MESSAGE);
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

    public String getContent() {
        return this.content;
    }

    public UUID getCreatorUUID() {
        return this.creatorUUID;
    }
}
