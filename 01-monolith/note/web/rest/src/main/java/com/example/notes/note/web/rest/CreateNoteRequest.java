package com.example.notes.note.web.rest;

import jakarta.validation.constraints.NotNull;

record CreateNoteRequest(@NotNull String content) {

}
