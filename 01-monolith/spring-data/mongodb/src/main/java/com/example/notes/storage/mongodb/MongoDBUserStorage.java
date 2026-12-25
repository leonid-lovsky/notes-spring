package com.example.notes.storage.mongodb;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.port.out.UserCreation;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class MongoDBUserStorage implements UserStorage {

    private final MongoDBUserRepository userRepository;

    MongoDBUserStorage(MongoDBUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserCreation create(User user) {
        MongoDBUser newUser = MongoDBUser.from(user);
        try {
            this.userRepository.insert(newUser);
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
            .map(MongoDBUser::toUser);
    }

    @Override
    public Optional<User> findByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.findByNormalizedUsername(normalizedUsername)
            .map(MongoDBUser::toUser);
    }

    @Override
    public boolean existsByNormalizedUsername(String normalizedUsername) {
        return this.userRepository.existsByNormalizedUsername(normalizedUsername);
    }
}
