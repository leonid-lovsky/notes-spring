package com.example.notes.note.storage.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

interface MongoDBNoteRepository extends MongoRepository<MongoDBNote, UUID> {

    List<MongoDBNote> findByCreatorUUID(UUID creatorUUID);

    void deleteByCreatorUUID(UUID creatorUUID);
}
