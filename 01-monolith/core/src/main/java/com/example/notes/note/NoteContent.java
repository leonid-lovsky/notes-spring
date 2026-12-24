package com.example.notes.note;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public record NoteContent(String value) {

    public NoteContent {
        Objects.requireNonNull(value, NoteConstants.CONTENT_NULL_MESSAGE);
        Set<NoteContentRule> brokenRules = brokenRules(value);
        if (!brokenRules.isEmpty()) {
            throw new InvalidNoteContentException(brokenRules);
        }
    }

    static Set<NoteContentRule> brokenRules(String value) {
        Set<NoteContentRule> brokenRules = EnumSet.noneOf(NoteContentRule.class);
        for (NoteContentRule rule : NoteContentRule.values()) {
            if (isBroken(rule, value)) {
                brokenRules.add(rule);
            }
        }
        return brokenRules;
    }

    private static boolean isBroken(NoteContentRule rule, String value) {
        return switch (rule) {
            case MAX_LENGTH -> value.length() > NoteConstants.CONTENT_MAX_LENGTH;
            case CHARACTERS -> !value.matches(NoteConstants.CONTENT_CHARACTERS_PATTERN);
        };
    }
}
