package com.example.notes.note.domain;

import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record NoteVersion(Long value) implements ValueObject {

    public static final NoteVersion INITIAL = new NoteVersion(0L);

    public NoteVersion {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }
}
