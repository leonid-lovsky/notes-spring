package com.example.notes.storage.jpa.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface JPAUserRepository extends JpaRepository<JPAUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<JPAUser> findByNormalizedUsername(String normalizedUsername);
}
