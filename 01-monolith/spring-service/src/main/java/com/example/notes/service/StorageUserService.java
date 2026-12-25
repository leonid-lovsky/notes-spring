package com.example.notes.service;

import com.example.notes.record.CurrentTime;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.in.UserService;
import com.example.notes.user.port.in.UsernameTakenException;
import com.example.notes.user.port.out.PasswordHasher;
import com.example.notes.user.port.out.UserCreation;
import com.example.notes.user.port.out.UserStorage;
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
