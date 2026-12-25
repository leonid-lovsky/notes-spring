package com.example.notes.storage.mongodb;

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
class MongoDBNoteStorage implements CreateNoteStorage, ReadNoteStorage, ReadNotesStorage {

    private final MongoDBNoteRepository noteRepository;

    MongoDBNoteStorage(MongoDBNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteCreation create(Note note) {
        MongoDBNote newNote = MongoDBNote.from(note);
        try {
            this.noteRepository.insert(newNote);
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
            .map(MongoDBNote::toNote);
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        return this.noteRepository.findByCreatorUUID(creatorId.value()).stream()
            .map(MongoDBNote::toNote)
            .toList();
    }
}
