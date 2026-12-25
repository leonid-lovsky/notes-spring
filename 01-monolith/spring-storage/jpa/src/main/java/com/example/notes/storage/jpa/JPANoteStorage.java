package com.example.notes.storage.jpa;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class JPANoteStorage implements CreateNoteStorage, ReadNotesStorage {

    private final JPANoteRepository noteRepository;
    private final JPAUserRepository userRepository;

    JPANoteStorage(JPANoteRepository noteRepository, JPAUserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void create(Note note) {
        JPAUser creator = this.userRepository.getReferenceById(note.getCreatorId().value());
        JPANote newNote = JPANote.from(note, creator);
        this.noteRepository.saveAndFlush(newNote);
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        return this.noteRepository.findByCreatorUuid(creatorId.value()).stream()
            .map(JPANote::toNote)
            .toList();
    }
}
