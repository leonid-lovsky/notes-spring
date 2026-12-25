package com.example.notes.note.model;

import com.example.notes.common.validation.Rule;
import com.example.notes.common.validation.Rules;

public record NoteContent(String value) {

    public static final Rules RULES = Rules.of(
        Rule.longest("note.content.too-long", NoteConstants.CONTENT_MAX_LENGTH),
        Rule.onlyText("note.content.characters")
    );

    public NoteContent {
        RULES.require(value);
    }
}
