package com.example.notes.note.model.values;

import com.example.notes.common.model.values.EntityId;
import com.example.notes.validation.Rules;

import java.util.UUID;

public final class NoteCreatorId extends EntityId {

    public static final Rules<UUID> RULES = Rules.of();

    public NoteCreatorId(UUID value) {
        super(value, RULES);
    }

    public static NoteCreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new NoteCreatorId(value);
    }
}
