package com.example.notes.note.storage.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface JPANoteRepository extends JpaRepository<JPANote, UUID> {

    List<JPANote> findByCreatorUUID(UUID creatorUUID);
}
