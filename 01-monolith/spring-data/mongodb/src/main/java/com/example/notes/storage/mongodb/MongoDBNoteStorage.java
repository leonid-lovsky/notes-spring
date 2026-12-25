package com.example.notes.storage.mongodb;

import com.example.notes.note.model.Note;
import com.example.notes.note.port.out.NoteStorage;
import com.example.notes.user.model.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;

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
    public List<Note> findByCreatorId(UserId creatorId) {
        return this.noteRepository.findByCreatorUUID(creatorId.value()).stream()
            .map(MongoDBNote::toNote)
            .toList();
    }
}
