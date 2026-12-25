package com.example.notes.storage.jdbc.user;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;
import java.util.UUID;

interface JDBCUserRepository extends ListCrudRepository<JDBCUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<JDBCUser> findByNormalizedUsername(String normalizedUsername);
}
