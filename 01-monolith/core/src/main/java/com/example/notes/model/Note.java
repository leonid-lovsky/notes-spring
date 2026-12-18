package com.example.notes.model;

import java.util.Objects;
import java.util.UUID;

public final class Note {

    private final UUID uuid;
    private final long version;
    private final String content;
    private final UUID creatorUUID;

    public Note(UUID uuid, String content, UUID creatorUUID) {
        this(uuid, ModelConstants.INITIAL_VERSION, content, creatorUUID);
    }

    public Note(UUID uuid, long version, String content, UUID creatorUUID) {
        this.uuid = Objects.requireNonNull(uuid, ModelConstants.UUID_NULL_MESSAGE);
        this.version = version;
        this.content = Objects.requireNonNull(content, ModelConstants.NOTE_CONTENT_NULL_MESSAGE);
        this.creatorUUID = Objects.requireNonNull(creatorUUID, ModelConstants.NOTE_CREATOR_NULL_MESSAGE);
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public long getVersion() {
        return this.version;
    }

    public String getContent() {
        return this.content;
    }

    public UUID getCreatorUUID() {
        return this.creatorUUID;
    }
}
