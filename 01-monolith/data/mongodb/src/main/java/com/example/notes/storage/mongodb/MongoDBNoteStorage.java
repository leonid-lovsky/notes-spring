package com.example.notes.storage.mongodb;

import com.example.notes.model.Note;
import com.example.notes.storage.NoteStorage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
class MongoDBNoteStorage implements NoteStorage {

    private final MongoDBNoteRepository noteRepository;

    MongoDBNoteStorage(MongoDBNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public void create(Note note) {
        MongoDBNote newNote = MongoDBNote.from(note);
        this.noteRepository.insert(newNote);
    }

    @Override
    public List<Note> findByCreatorUUID(UUID creatorUUID) {
        return this.noteRepository.findByCreatorUUID(creatorUUID).stream()
            .map(MongoDBNote::toNote)
            .toList();
    }
}
