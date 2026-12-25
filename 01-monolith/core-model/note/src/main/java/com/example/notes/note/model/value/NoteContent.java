package com.example.notes.note.model.value;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;

public record NoteContent(String value) {

    public static final Rules RULES = Rules.of(
        Rule.longest("note.content.too-long", NoteConstants.CONTENT_MAX_LENGTH),
        Rule.onlyText("note.content.characters")
    );

    public NoteContent {
        RULES.require(value);
    }

    // the text that a record makes of its fields would put the note into a log
    @Override
    public String toString() {
        return NoteConstants.CONTENT_TEXT;
    }
}
