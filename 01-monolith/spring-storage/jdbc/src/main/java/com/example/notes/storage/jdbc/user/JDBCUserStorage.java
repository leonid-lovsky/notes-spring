package com.example.notes.storage.jdbc.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JDBCUserStorage implements CreateUserStorage, ReadUserStorage, ReadPasswordHashStorage {

    private final JDBCUserRepository userRepository;

    JDBCUserStorage(JDBCUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(Entity<User, UserId> user, PasswordHash passwordHash) {
        JDBCUser newUser = JDBCUser.from(user, passwordHash);
        try {
            this.userRepository.save(newUser);
            return UserCreation.CREATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.existsByNormalizedUsername(user.attributes().normalizedUsername())) {
                return UserCreation.USERNAME_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public Optional<Entity<User, UserId>> readById(UserId id) {
        return this.userRepository.findById(id.value())
            .map(JDBCUser::toUser);
    }

    @Override
    public Optional<Entity<User, UserId>> readByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername.value())
            .map(JDBCUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername.value());
    }

    @Override
    public Optional<PasswordHash> readByUserId(UserId userId) {
        return this.userRepository.findById(userId.value())
            .map(JDBCUser::toPasswordHash);
    }
}
