package com.example.notes.note.web.rest;

import jakarta.validation.constraints.NotNull;

record UpdateNoteRequest(@NotNull Long version, @NotNull String content) {

    @Override
    public String toString() {
        return "UpdateNoteRequest[hidden]";
    }
}
