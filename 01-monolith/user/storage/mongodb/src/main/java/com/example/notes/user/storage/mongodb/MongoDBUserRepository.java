package com.example.notes.user.storage.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

interface MongoDBUserRepository extends MongoRepository<MongoDBUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<MongoDBUser> findByNormalizedUsername(String normalizedUsername);
}
