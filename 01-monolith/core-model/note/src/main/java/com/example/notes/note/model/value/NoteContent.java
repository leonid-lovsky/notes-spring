package com.example.notes.note.model.value;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.note.model.constant.NoteConstants;

public record NoteContent(String value) {

    public static final Rules RULES = Rules.of(
        Rule.longest("note.content.too-long", NoteConstants.CONTENT_MAX_LENGTH),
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
