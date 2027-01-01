package com.example.notes.note.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record NoteCreatedAt(Instant value) implements ValueObject {

    public NoteCreatedAt {
        Objects.requireNonNull(value, "value");
    }
}
