package com.example.notes.user;

import com.example.notes.record.CurrentTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Validated
public class StorageUserService implements UserService {

    private final UserStorage userStorage;
    private final PasswordEncoder passwordEncoder;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageUserService(UserStorage userStorage, PasswordEncoder passwordEncoder) {
        this.userStorage = userStorage;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User create(@Username String username, @Password String password) {
        String normalizedUsername = User.normalize(username);
        if (this.userStorage.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        String passwordHash = this.passwordEncoder.encode(password);
        UUID userUUID = UUID.randomUUID();
        Instant createdAt = CurrentTime.now();
        User user = new User(userUUID, createdAt, username, passwordHash);
        UserCreation creation = this.userStorage.create(user);
        return switch (creation) {
            case CREATED -> user;
            case USERNAME_TAKEN -> throw new UsernameTakenException(username);
        };
    }

    @Override
    public Optional<User> findByUUID(UUID uuid) {
        return this.userStorage.findByUUID(uuid);
    }
}
