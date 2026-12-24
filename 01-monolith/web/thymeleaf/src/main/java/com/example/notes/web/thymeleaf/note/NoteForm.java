package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.ValidNoteContent;
import org.jspecify.annotations.Nullable;

public class NoteForm {

    @Nullable
    @ValidNoteContent
    private String content;

    @Nullable
    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
