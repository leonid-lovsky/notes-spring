package com.example.notes.note.domain;

import com.example.notes.core.domain.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record Note(NoteId id, NoteContent content, NoteCreatorId creatorId, NoteVersion version, NoteCreatedAt createdAt, NoteUpdatedAt updatedAt) implements AggregateRoot<Note, NoteId> {

    public Note {
        Objects.requireNonNull(id, NoteConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
        Objects.requireNonNull(version, NoteConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, NoteConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, NoteConstants.UPDATED_AT_NULL_MESSAGE);
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(NoteConstants.UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt.value(), createdAt.value()));
        }
    }

    public Note(NoteId id, NoteContent content, NoteCreatorId creatorId, NoteCreatedAt createdAt) {
        NoteUpdatedAt initialUpdatedAt = new NoteUpdatedAt(createdAt);
        this(id, content, creatorId, NoteVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    @Override
    public NoteId getId() {
        return this.id;
    }

    public Note withContent(NoteContent newContent, NoteUpdatedAt changedAt) {
        NoteUpdatedAt latestUpdatedAt = changedAt.laterOf(this.updatedAt);
        return new Note(this.id, newContent, this.creatorId, this.version, this.createdAt, latestUpdatedAt);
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
