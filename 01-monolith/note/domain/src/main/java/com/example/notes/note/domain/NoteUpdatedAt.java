package com.example.notes.note.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record NoteUpdatedAt(Instant value) implements ValueObject {

    public NoteUpdatedAt {
        Objects.requireNonNull(value, "value");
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
