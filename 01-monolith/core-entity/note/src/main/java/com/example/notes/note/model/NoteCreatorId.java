package com.example.notes.note.model;

import com.example.notes.common.model.EntityId;

import java.util.UUID;

public final class NoteCreatorId extends EntityId {

    public NoteCreatorId(UUID value) {
        super(value);
    }

    public static NoteCreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new NoteCreatorId(value);
    }
}
