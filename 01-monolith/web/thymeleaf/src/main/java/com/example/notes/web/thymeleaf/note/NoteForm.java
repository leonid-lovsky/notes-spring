package com.example.notes.web.thymeleaf.note;

import org.jspecify.annotations.Nullable;

public class NoteForm {

    @Nullable
    private String content;

    @Nullable
    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
