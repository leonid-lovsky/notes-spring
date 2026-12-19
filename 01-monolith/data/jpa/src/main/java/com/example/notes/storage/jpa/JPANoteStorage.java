package com.example.notes.storage.jpa;

import com.example.notes.model.Note;
import com.example.notes.storage.NoteStorage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
class JPANoteStorage implements NoteStorage {

    private final JPANoteRepository noteRepository;
    private final JPAUserRepository userRepository;

    JPANoteStorage(JPANoteRepository noteRepository, JPAUserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void create(Note note) {
        JPAUser creator = this.userRepository.getReferenceById(note.getCreatorUUID());
        JPANote newNote = JPANote.from(note, creator);
        this.noteRepository.saveAndFlush(newNote);
    }

    @Override
    public List<Note> findByCreatorUUID(UUID creatorUUID) {
        return this.noteRepository.findByCreatorUuid(creatorUUID).stream()
            .map(JPANote::toNote)
            .toList();
    }
}
