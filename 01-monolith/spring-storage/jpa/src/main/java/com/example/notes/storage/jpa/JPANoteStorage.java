package com.example.notes.storage.jpa;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class JPANoteStorage implements CreateNoteStorage, ReadNoteStorage, ReadNotesStorage {

    private final JPANoteRepository noteRepository;
    private final JPAUserRepository userRepository;

    JPANoteStorage(JPANoteRepository noteRepository, JPAUserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Override
    public NoteCreation create(Note note) {
        JPAUser creator = this.userRepository.getReferenceById(note.getCreatorId().value());
        JPANote newNote = JPANote.from(note, creator);
        try {
            this.noteRepository.saveAndFlush(newNote);
            return NoteCreation.CREATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.noteRepository.existsById(note.getId().value())) {
                return NoteCreation.ID_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public Optional<Note> readById(NoteId id) {
        return this.noteRepository.findById(id.value())
            .map(JPANote::toNote);
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        return this.noteRepository.findByCreatorUuid(creatorId.value()).stream()
            .map(JPANote::toNote)
            .toList();
    }
}
