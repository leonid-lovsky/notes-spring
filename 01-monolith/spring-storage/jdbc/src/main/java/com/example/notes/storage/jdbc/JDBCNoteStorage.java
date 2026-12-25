package com.example.notes.storage.jdbc;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
class JDBCNoteStorage implements CreateNoteStorage, ReadNotesStorage {

    private final JDBCNoteRepository noteRepository;

    JDBCNoteStorage(JDBCNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public void create(Note note) {
        JDBCNote newNote = JDBCNote.from(note);
        this.noteRepository.save(newNote);
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        AggregateReference<JDBCUser, UUID> creator = AggregateReference.to(creatorId.value());
        return this.noteRepository.findByCreator(creator).stream()
            .map(JDBCNote::toNote)
            .toList();
    }
}
