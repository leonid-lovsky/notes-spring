package com.example.notes.storage.mongodb;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class MongoDBNoteStorage implements CreateNoteStorage, ReadNotesStorage {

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
    public List<Note> readByCreatorId(CreatorId creatorId) {
        return this.noteRepository.findByCreatorUUID(creatorId.value()).stream()
            .map(MongoDBNote::toNote)
            .toList();
    }
}
