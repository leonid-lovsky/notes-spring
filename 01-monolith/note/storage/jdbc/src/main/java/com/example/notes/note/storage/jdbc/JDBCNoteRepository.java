package com.example.notes.note.storage.jdbc;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

interface JDBCNoteRepository extends ListCrudRepository<JDBCNote, UUID> {

    List<JDBCNote> findByCreatorUUID(UUID creatorUUID);

    void deleteByCreatorUUID(UUID creatorUUID);
}
