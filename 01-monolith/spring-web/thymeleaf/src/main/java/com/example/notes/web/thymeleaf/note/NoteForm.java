package com.example.notes.web.thymeleaf.note;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class NoteForm {

    @Nullable
    private UUID noteId;

    @Nullable
    private String content;

    @Nullable
    public UUID getNoteId() {
        return this.noteId;
    }

    public void setNoteId(UUID noteId) {
        this.noteId = noteId;
    }

    @Nullable
    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
