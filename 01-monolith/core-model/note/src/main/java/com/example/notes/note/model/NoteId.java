package com.example.notes.note.model;

import com.example.notes.common.model.EntityId;

import java.util.UUID;

public final class NoteId extends EntityId {

    public NoteId(UUID value) {
        super(value);
    }
}
