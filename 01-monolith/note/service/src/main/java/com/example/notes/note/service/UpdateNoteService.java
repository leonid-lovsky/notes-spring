package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;

import java.util.Optional;

public interface UpdateNoteService {

    Optional<Note> update(NoteId id, NoteVersion seenVersion, NoteContent content, NoteCreatorId creatorId);
}
