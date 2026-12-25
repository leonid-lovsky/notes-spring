package com.example.notes.service;

import com.example.notes.record.CurrentTime;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.in.CreateUserUseCase;
import com.example.notes.user.port.in.UsernameTakenException;
import com.example.notes.user.port.out.PasswordHasher;
import com.example.notes.user.port.out.UserCreation;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CreateUserService implements CreateUserUseCase {

    private final UserStorage userStorage;
    private final PasswordHasher passwordHasher;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public CreateUserService(UserStorage userStorage, PasswordHasher passwordHasher) {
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
}
