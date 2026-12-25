package com.example.notes.note.model.value;

import com.example.notes.note.model.constant.NoteConstants;
import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) {

    public NoteId {
        Objects.requireNonNull(value, NoteConstants.ID_NULL_MESSAGE);
    }
}
