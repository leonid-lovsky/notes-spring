package com.example.notes.note.storage.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface JpaNoteRepository extends JpaRepository<JpaNote, UUID> {

    List<JpaNote> findByCreatorUuid(UUID creatorUuid);
}
