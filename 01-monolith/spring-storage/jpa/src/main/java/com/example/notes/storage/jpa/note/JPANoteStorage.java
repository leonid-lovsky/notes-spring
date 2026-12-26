package com.example.notes.storage.jpa.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteId;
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
class JPANoteStorage implements CreateNoteStorage, ReadNoteStorage, ReadNotesStorage, UpdateNoteStorage {

    private final JPANoteRepository noteRepository;

    JPANoteStorage(JPANoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteCreation create(Entity<Note, NoteId> note) {
        JPANote newNote = JPANote.forInsert(note);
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
    public Optional<Entity<Note, NoteId>> readById(NoteId id) {
        return this.noteRepository.findById(id.value())
            .map(JPANote::toNote);
    }

    @Override
    public List<Entity<Note, NoteId>> readByCreatorId(NoteCreatorId creatorId) {
        return this.noteRepository.findByCreatorUUID(creatorId.value()).stream()
            .map(JPANote::toNote)
            .toList();
    }

    @Override
    public NoteUpdate update(Entity<Note, NoteId> note) {
        JPANote updatedNote = JPANote.forUpdate(note);
        try {
            this.noteRepository.saveAndFlush(updatedNote);
            return NoteUpdate.UPDATED;
        } catch (OptimisticLockingFailureException exception) {
            return NoteUpdate.OUTDATED;
        }
    }
}
