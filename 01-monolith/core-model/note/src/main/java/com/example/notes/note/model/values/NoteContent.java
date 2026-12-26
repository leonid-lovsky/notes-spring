package com.example.notes.note.model.values;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.note.model.constants.NoteConstants;
import com.example.notes.common.model.values.ValueObject;

public final class NoteContent extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(
        Rule.onlyText("note.content.characters")
    );

    public NoteContent(String value) {
        super(value, RULES);
    }

    @Override
    public String toString() {
        return NoteConstants.HIDDEN_CONTENT;
    }
}
