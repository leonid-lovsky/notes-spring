package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.value.NoteContent;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class NoteForm {

    @Nullable
    private UUID noteId;

    // the version of the note when the page was opened; a note that is not created yet has none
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

    // a note may be empty, so a request without the field is an empty note as well
    NoteContent toNoteContent() {
        String typedContent = Objects.requireNonNullElse(this.content, "");
        return new NoteContent(typedContent);
    }
}
