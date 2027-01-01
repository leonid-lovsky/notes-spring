package com.example.notes.user.storage.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface JpaUserRepository extends JpaRepository<JpaUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<JpaUser> findByNormalizedUsername(String normalizedUsername);
}
