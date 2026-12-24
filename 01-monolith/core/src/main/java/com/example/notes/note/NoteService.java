package com.example.notes.note;

import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface NoteService {

    Note create(String content, UUID creatorUUID);

    List<Note> findByCreatorUUID(UUID creatorUUID);
}
