package com.example.notes.service;

import com.example.notes.model.User;
import com.example.notes.model.UsernameTakenException;
import com.example.notes.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User create(String username, String password) {
        String normalizedUsername = User.normalize(username);
        if (this.userRepository.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        String passwordHash = this.passwordEncoder.encode(password);
        User user = new User(username, passwordHash);
        return this.userRepository.save(user);
    }
}
