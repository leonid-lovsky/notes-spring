package com.example.notes.service;

import com.example.notes.model.User;
import com.example.notes.model.UsernameTakenException;
import com.example.notes.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User create(String username) {
        String normalizedUsername = User.normalize(username);
        if (this.userRepository.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        User user = new User(username);
        return this.userRepository.save(user);
    }
}
