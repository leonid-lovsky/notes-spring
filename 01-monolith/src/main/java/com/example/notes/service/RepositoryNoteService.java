package com.example.notes.service;

import com.example.notes.model.Note;
import com.example.notes.model.User;
import com.example.notes.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepositoryNoteService implements NoteService {

    private final NoteRepository noteRepository;

    public RepositoryNoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    @Transactional
    public Note create(String content, User owner) {
        Note note = new Note(content, owner);
        return this.noteRepository.save(note);
    }
}
