package com.example.notes.note.model;

import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record NoteVersion(Long value) implements ValueObject {

    public static final NoteVersion INITIAL = new NoteVersion(0L);

    public NoteVersion {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }
}
