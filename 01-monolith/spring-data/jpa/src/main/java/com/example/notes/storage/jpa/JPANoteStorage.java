package com.example.notes.storage.jpa;

import com.example.notes.note.Note;
import com.example.notes.note.NoteStorage;
import com.example.notes.user.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;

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
        JPAUser creator = this.userRepository.getReferenceById(note.getCreatorId().value());
        JPANote newNote = JPANote.from(note, creator);
        this.noteRepository.saveAndFlush(newNote);
    }

    @Override
    public List<Note> findByCreatorId(UserId creatorId) {
        return this.noteRepository.findByCreatorUuid(creatorId.value()).stream()
            .map(JPANote::toNote)
            .toList();
    }
}
