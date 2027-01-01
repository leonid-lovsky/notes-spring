package com.example.notes.note.storage.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

interface JPANoteRepository extends JpaRepository<JPANote, UUID> {

    List<JPANote> findByCreatorUUID(UUID creatorUUID);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from JPANote note where note.uuid = :uuid")
    void deleteByUUID(UUID uuid);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from JPANote note where note.creatorUUID = :creatorUUID")
    void deleteByCreatorUUID(UUID creatorUUID);
}
