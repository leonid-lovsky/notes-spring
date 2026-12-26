package com.example.notes.note.model.entity;

import com.example.notes.note.model.constants.NoteConstants;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.validation.Validatable;

import java.util.Objects;

public record Note(NoteContent content, NoteCreatorId creatorId) implements Validatable {

    @Override
    public void validate() {
        Objects.requireNonNull(this.content, NoteConstants.CONTENT_NULL_MESSAGE);
        Objects.requireNonNull(this.creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    public Note withContent(NoteContent newContent) {
        return new Note(newContent, this.creatorId);
    }
}
