package com.example.notes.repository;

import com.example.notes.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    Optional<User> findByUuid(UUID uuid);
}
