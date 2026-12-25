package com.example.notes.note.model.values;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.note.model.constants.NoteConstants;
import com.example.notes.common.model.values.ValueObject;

public record NoteContent(String value) implements ValueObject<String> {

    public static final Rules RULES = Rules.of(
        Rule.longest("note.content.too-long", NoteConstants.CONTENT_MAX_CHARACTERS),
        Rule.onlyText("note.content.characters")
    );

    public NoteContent {
        RULES.require(value);
    }

    @Override
    public String toString() {
        return NoteConstants.HIDDEN_CONTENT;
    }
}
