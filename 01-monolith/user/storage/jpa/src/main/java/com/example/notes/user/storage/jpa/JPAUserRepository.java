package com.example.notes.user.storage.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

interface JPAUserRepository extends JpaRepository<JPAUser, UUID> {

    boolean existsByNormalizedUsername(String normalizedUsername);

    Optional<JPAUser> findByNormalizedUsername(String normalizedUsername);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from JPAUser user where user.uuid = :uuid")
    void deleteByUUID(UUID uuid);
}
