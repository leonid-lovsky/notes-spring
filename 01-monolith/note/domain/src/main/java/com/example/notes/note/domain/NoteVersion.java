package com.example.notes.note.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.util.Objects;

public record NoteVersion(Long value) implements ValueObject {

    public static final NoteVersion INITIAL = new NoteVersion(0L);

    public NoteVersion {
        Objects.requireNonNull(value, "value");
    }
}
