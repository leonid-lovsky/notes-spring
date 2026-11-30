package com.example.notes;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<Note> findAll() {
        return this.noteRepository.findAll();
    }

    @Transactional
    public Note create(String content, User owner) {
        Note note = new Note(content, owner);
        return this.noteRepository.save(note);
    }
}
