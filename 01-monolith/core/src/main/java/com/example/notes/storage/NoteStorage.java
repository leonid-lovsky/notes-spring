package com.example.notes.storage;

import com.example.notes.model.Note;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface NoteStorage {

    void create(@Valid Note note);

    List<Note> findByCreatorUUID(UUID creatorUUID);
}
