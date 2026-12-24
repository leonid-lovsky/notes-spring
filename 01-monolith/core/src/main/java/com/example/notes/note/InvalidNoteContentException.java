package com.example.notes.note;

import java.util.Set;

public class InvalidNoteContentException extends RuntimeException {

    public InvalidNoteContentException(Set<NoteContentRule> brokenRules) {
        super(NoteConstants.CONTENT_INVALID_MESSAGE.formatted(brokenRules));
    }
}
