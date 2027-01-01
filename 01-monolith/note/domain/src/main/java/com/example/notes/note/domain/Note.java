package com.example.notes.note.domain;

import com.example.notes.core.domain.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record Note(NoteId id, NoteContent content, NoteCreatorId creatorId, NoteVersion version, NoteCreatedAt createdAt, NoteUpdatedAt updatedAt) implements AggregateRoot<Note, NoteId> {

    public Note {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(creatorId, "creatorId");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt %s must not be before createdAt %s".formatted(updatedAt.value(), createdAt.value()));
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
