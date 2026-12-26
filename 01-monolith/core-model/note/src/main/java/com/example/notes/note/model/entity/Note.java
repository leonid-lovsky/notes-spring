package com.example.notes.note.model.entity;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.constants.NoteConstants;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

import java.util.Objects;

public final class Note extends Entity<NoteId> {

    private final NoteContent content;
    private final NoteCreatorId creatorId;

    public Note(NoteId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, NoteContent content, NoteCreatorId creatorId) {
        super(id, version, createdAt, updatedAt);
        this.content = Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        this.creatorId = Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public Note(NoteId id, EntityCreatedAt createdAt, NoteContent content, NoteCreatorId creatorId) {
        super(id, createdAt);
        this.content = Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        this.creatorId = Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public Note(Note previous, NoteContent newContent, EntityUpdatedAt changedAt) {
        super(previous, changedAt);
        this.content = Objects.requireNonNull(newContent, NoteConstants.CONTENT_NULL_MESSAGE);
        this.creatorId = previous.creatorId;
    }

    public NoteContent content() {
        return this.content;
    }

    public NoteCreatorId creatorId() {
        return this.creatorId;
    }

    public Note withContent(NoteContent newContent, EntityUpdatedAt changedAt) {
        return new Note(this, newContent, changedAt);
    }

    @Override
    public String toString() {
        return NoteConstants.NOTE_AS_TEXT.formatted(this.id(), this.version(), this.createdAt(), this.updatedAt(), this.content, this.creatorId);
    }
}
