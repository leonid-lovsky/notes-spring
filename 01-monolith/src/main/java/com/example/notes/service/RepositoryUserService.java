package com.example.notes.service;

import com.example.notes.model.Password;
import com.example.notes.model.User;
import com.example.notes.model.Username;
import com.example.notes.model.UsernameTakenException;
import com.example.notes.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;
import java.util.UUID;

@Service
@Validated
public class RepositoryUserService implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RepositoryUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User create(@Username String username, @Password String password) {
        String normalizedUsername = User.normalize(username);
        if (this.userRepository.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        String passwordHash = this.passwordEncoder.encode(password);
        User user = new User(username, passwordHash);
        return this.userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUUID(UUID uuid) {
        return this.userRepository.findByUuid(uuid);
    }
}
