package com.example.notes.note.model;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.value.NoteConstants;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteCreatedAt;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteUpdatedAt;
import com.example.notes.note.model.value.NoteVersion;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record Note(NoteId id, NoteVersion version, NoteCreatedAt createdAt, NoteUpdatedAt updatedAt, NoteContent content, CreatorId creatorId) {

    public Note {
        Objects.requireNonNull(id, NoteConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(version, NoteConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, NoteConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, NoteConstants.UPDATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public Note(NoteId id, NoteCreatedAt createdAt, NoteContent content, CreatorId creatorId) {
        NoteUpdatedAt initialUpdatedAt = new NoteUpdatedAt(createdAt.value());
        this(id, NoteVersion.INITIAL, createdAt, initialUpdatedAt, content, creatorId);
    }

    // the version stays the one that was read, because only the storage increases it
    public Note withContent(NoteContent newContent, NoteUpdatedAt changedAt) {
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
