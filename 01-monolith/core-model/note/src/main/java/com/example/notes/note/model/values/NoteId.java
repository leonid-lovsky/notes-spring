package com.example.notes.note.model.values;

import com.example.notes.common.model.values.EntityId;

import java.util.UUID;

public final class NoteId extends EntityId {

    public NoteId(UUID value) {
        super(value);
    }
}
