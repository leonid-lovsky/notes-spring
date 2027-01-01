package com.example.notes.note.storage.jpa;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class JpaNoteStorage implements CreateNoteStorage, ReadNoteStorage, ReadNotesStorage, UpdateNoteStorage {

    private final JpaNoteRepository noteRepository;

    JpaNoteStorage(JpaNoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteCreation create(Note note) {
        JpaNote newNote = JpaNote.forInsert(note);
        try {
            this.noteRepository.saveAndFlush(newNote);
            return NoteCreation.CREATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.noteRepository.existsById(note.id().value())) {
                return NoteCreation.ID_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public Optional<Note> readById(NoteId id) {
        return this.noteRepository.findById(id.value())
            .map(JpaNote::toNote);
    }

    @Override
    public List<Note> readByCreatorId(NoteCreatorId creatorId) {
        return this.noteRepository.findByCreatorUuid(creatorId.value()).stream()
            .map(JpaNote::toNote)
            .toList();
    }

    @Override
    public NoteUpdate update(Note note) {
        JpaNote updatedNote = JpaNote.forUpdate(note);
        try {
            this.noteRepository.saveAndFlush(updatedNote);
            return NoteUpdate.UPDATED;
        } catch (OptimisticLockingFailureException exception) {
            return NoteUpdate.OUTDATED;
        }
    }
}
