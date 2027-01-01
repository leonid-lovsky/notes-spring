package com.example.notes.note.model;

import com.example.notes.common.model.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record NoteUpdatedAt(Instant value) implements ValueObject {

    public NoteUpdatedAt {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }

    public NoteUpdatedAt(NoteCreatedAt createdAt) {
        this(createdAt.value());
    }

    public boolean isBefore(NoteCreatedAt createdAt) {
        return this.value.isBefore(createdAt.value());
    }

    public NoteUpdatedAt laterOf(NoteUpdatedAt previous) {
        boolean earlier = this.value.isBefore(previous.value);
        return earlier ? previous : this;
    }
}
