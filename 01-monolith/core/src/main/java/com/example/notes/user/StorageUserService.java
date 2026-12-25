package com.example.notes.user;

import com.example.notes.record.CurrentTime;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class StorageUserService implements UserService {

    private final UserStorage userStorage;
    private final PasswordHasher passwordHasher;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageUserService(UserStorage userStorage, PasswordHasher passwordHasher) {
        this.userStorage = userStorage;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public User create(Username username, Password password) {
        String normalizedUsername = username.normalized();
        if (this.userStorage.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        PasswordHash passwordHash = this.passwordHasher.hash(password);
        UserId userId = UserId.random();
        Instant createdAt = CurrentTime.now();
        User user = new User(userId, createdAt, username, passwordHash);
        UserCreation creation = this.userStorage.create(user);
        return switch (creation) {
            case CREATED -> user;
            case USERNAME_TAKEN -> throw new UsernameTakenException(username);
        };
    }

    @Override
    public Optional<User> findById(UserId id) {
        return this.userStorage.findById(id);
    }
}
