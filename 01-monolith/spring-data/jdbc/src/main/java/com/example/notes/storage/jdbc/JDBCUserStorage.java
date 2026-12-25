package com.example.notes.storage.jdbc;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.port.out.UserCreation;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JDBCUserStorage implements UserStorage {

    private final JDBCUserRepository userRepository;

    JDBCUserStorage(JDBCUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(User user) {
        JDBCUser newUser = JDBCUser.from(user);
        try {
            this.userRepository.save(newUser);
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
            .map(JDBCUser::toUser);
    }

    @Override
    public Optional<User> findByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername)
            .map(JDBCUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername);
    }
}
