package com.example.notes.storage.jdbc;

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

interface JDBCNoteRepository extends ListCrudRepository<JDBCNote, UUID> {

    List<JDBCNote> findByCreator(AggregateReference<JDBCUser, UUID> creator);
}
