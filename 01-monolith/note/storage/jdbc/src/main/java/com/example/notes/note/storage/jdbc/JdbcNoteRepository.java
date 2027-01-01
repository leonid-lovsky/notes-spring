package com.example.notes.note.storage.jdbc;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

interface JdbcNoteRepository extends ListCrudRepository<JdbcNote, UUID> {

    List<JdbcNote> findByCreatorUuid(UUID creatorUuid);
}
