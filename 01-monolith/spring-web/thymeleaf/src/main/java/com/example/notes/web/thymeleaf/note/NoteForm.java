package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.values.NoteContent;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class NoteForm {

    @Nullable
    private UUID noteId;

    @Nullable
    private Long version;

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
    public Long getVersion() {
        return this.version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    @Nullable
    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    NoteContent toNoteContent() {
        String contentOrEmpty = Objects.requireNonNullElse(this.content, "");
        return new NoteContent(contentOrEmpty);
    }
}
