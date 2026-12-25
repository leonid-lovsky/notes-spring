package com.example.notes.note.model.entity;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.constants.NoteConstants;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record Note(NoteId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, NoteContent content, NoteCreatorId creatorId) implements Entity<NoteId> {

    public Note {
        Objects.requireNonNull(id, CommonConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(version, CommonConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, CommonConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, CommonConstants.UPDATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public Note(NoteId id, EntityCreatedAt createdAt, NoteContent content, NoteCreatorId creatorId) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt.value());
        this(id, EntityVersion.INITIAL, createdAt, initialUpdatedAt, content, creatorId);
    }

    public Note withContent(NoteContent newContent, EntityUpdatedAt changedAt) {
        return new Note(this.id, this.version, this.createdAt, changedAt, newContent, this.creatorId);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof Note otherNote && this.id.equals(otherNote.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
