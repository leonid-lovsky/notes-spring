package com.example.notes.storage.jdbc;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class JDBCNoteStorage implements CreateNoteStorage, ReadNoteStorage, ReadNotesStorage, UpdateNoteStorage {

    private final JDBCNoteRepository noteRepository;

    JDBCNoteStorage(JDBCNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteCreation create(Note note) {
        JDBCNote newNote = JDBCNote.forInsert(note);
        try {
            this.noteRepository.save(newNote);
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
            .map(JDBCNote::toNote);
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        AggregateReference<JDBCUser, UUID> creator = AggregateReference.to(creatorId.value());
        return this.noteRepository.findByCreator(creator).stream()
            .map(JDBCNote::toNote)
            .toList();
    }

    @Override
    public NoteUpdate update(Note note) {
        JDBCNote updatedNote = JDBCNote.forUpdate(note);
        try {
            this.noteRepository.save(updatedNote);
            return NoteUpdate.UPDATED;
        } catch (OptimisticLockingFailureException exception) {
            return NoteUpdate.OUTDATED;
        }
    }
}
