package com.example.notes.user.storage.jdbc;

import com.example.notes.user.domain.NormalizedUsername;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JdbcUserStorage implements CreateUserStorage, ReadUserStorage, ReadPasswordHashStorage {

    private final JdbcUserRepository userRepository;

    JdbcUserStorage(JdbcUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(User user, PasswordHash passwordHash) {
        JdbcUser newUser = JdbcUser.from(user, passwordHash);
        try {
            this.userRepository.save(newUser);
            return UserCreation.CREATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.existsByNormalizedUsername(user.normalizedUsername())) {
                return UserCreation.USERNAME_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public Optional<User> readById(UserId id) {
        return this.userRepository.findById(id.value())
            .map(JdbcUser::toUser);
    }

    @Override
    public Optional<User> readByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername.value())
            .map(JdbcUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername.value());
    }

    @Override
    public Optional<PasswordHash> readByUserId(UserId userId) {
        return this.userRepository.findById(userId.value())
            .map(JdbcUser::toPasswordHash);
    }
}
