package com.example.notes.note.model.value;

public record NoteVersion(long value) {

    public static final NoteVersion INITIAL = new NoteVersion(0);
}
