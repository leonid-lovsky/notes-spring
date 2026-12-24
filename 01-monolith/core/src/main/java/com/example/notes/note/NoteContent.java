package com.example.notes.note;

import com.example.notes.value.ValueValidator;

public record NoteContent(@ValidNoteContent String value) {

    public NoteContent {
        ValueValidator.validate(NoteContent.class, value);
    }
}
