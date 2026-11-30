package com.example.notes;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User create(String username) {
        User user = new User(username);
        String normalizedUsername = User.normalize(username);
        if (userRepository.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        return userRepository.save(user);
    }
}
