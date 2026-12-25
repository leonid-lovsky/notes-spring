package com.example.notes.note;

import com.example.notes.rule.Rule;
import com.example.notes.rule.Rules;

public record NoteContent(String value) {

    public static final Rules RULES = Rules.of(
        Rule.longest("note.content.too-long", NoteConstants.CONTENT_MAX_LENGTH),
        Rule.onlyText("note.content.characters")
    );

    public NoteContent {
        RULES.require(value);
    }
}
