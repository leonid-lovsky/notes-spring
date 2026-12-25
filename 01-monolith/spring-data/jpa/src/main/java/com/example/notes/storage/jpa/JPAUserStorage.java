package com.example.notes.storage.jpa;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.port.out.UserCreation;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JPAUserStorage implements UserStorage {

    private final JPAUserRepository userRepository;

    JPAUserStorage(JPAUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(User user) {
        JPAUser newUser = JPAUser.from(user);
        try {
            this.userRepository.saveAndFlush(newUser);
            return UserCreation.CREATED;
        } catch (DataIntegrityViolationException exception) {
            if (this.existsByNormalizedUsername(user.getNormalizedUsername())) {
                return UserCreation.USERNAME_TAKEN;
            }
            throw exception;
        }
    }

    @Override
    public Optional<User> findById(UserId id) {
        return this.userRepository.findById(id.value())
            .map(JPAUser::toUser);
    }

    @Override
    public Optional<User> findByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername)
            .map(JPAUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername);
    }
}
