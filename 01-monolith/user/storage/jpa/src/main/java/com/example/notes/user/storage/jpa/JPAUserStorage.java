package com.example.notes.user.storage.jpa;

import com.example.notes.user.domain.NormalizedUsername;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.storage.DeleteUserStorage;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UpdateUserStorage;
import com.example.notes.user.storage.UserCreation;
import com.example.notes.user.storage.UserUpdate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JPAUserStorage implements CreateUserStorage, DeleteUserStorage, ReadUserStorage, ReadPasswordHashStorage, UpdateUserStorage {

    private final JPAUserRepository userRepository;

    JPAUserStorage(JPAUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(User user, PasswordHash passwordHash) {
        JPAUser newUser = JPAUser.forInsert(user, passwordHash);
        try {
            this.userRepository.saveAndFlush(newUser);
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
            .map(JPAUser::toUser);
    }

    @Override
    public Optional<User> readByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername.value())
            .map(JPAUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(NormalizedUsername normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername.value());
    }

    @Override
    public Optional<PasswordHash> readByUserId(UserId userId) {
        return this.userRepository.findById(userId.value())
            .map(JPAUser::toPasswordHash);
    }

    @Override
    public UserUpdate update(User user, PasswordHash passwordHash) {
        JPAUser updatedUser = JPAUser.forUpdate(user, passwordHash);
        try {
            this.userRepository.saveAndFlush(updatedUser);
            return UserUpdate.UPDATED;
        } catch (OptimisticLockingFailureException exception) {
            return UserUpdate.OUTDATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.existsByNormalizedUsername(user.normalizedUsername())) {
                return UserUpdate.USERNAME_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public void delete(UserId id) {
        this.userRepository.deleteByUUID(id.value());
    }
}
