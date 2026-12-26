package com.example.notes.note.model.values;

import com.example.notes.common.model.values.EntityId;
import com.example.notes.validation.Rules;

import java.util.UUID;

public final class NoteId extends EntityId {

    public static final Rules<UUID> RULES = Rules.of();

    public NoteId(UUID value) {
        super(value, RULES);
    }
}
