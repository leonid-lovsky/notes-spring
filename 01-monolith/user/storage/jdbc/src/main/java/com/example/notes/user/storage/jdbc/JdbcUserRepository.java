package com.example.notes.user.storage.jdbc;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;
import java.util.UUID;

interface JdbcUserRepository extends ListCrudRepository<JdbcUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<JdbcUser> findByNormalizedUsername(String normalizedUsername);
}
