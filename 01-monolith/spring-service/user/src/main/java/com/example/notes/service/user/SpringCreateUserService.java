package com.example.notes.service.user;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.security.PasswordHasher;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class SpringCreateUserService implements CreateUserService {

    private final CreateUserStorage createUserStorage;
    private final ReadUserStorage readUserStorage;
    private final PasswordHasher passwordHasher;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringCreateUserService(CreateUserStorage createUserStorage, ReadUserStorage readUserStorage, PasswordHasher passwordHasher) {
        this.createUserStorage = createUserStorage;
        this.readUserStorage = readUserStorage;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public User create(Username username, Password password) {
        String normalizedUsername = username.normalized();
        if (this.readUserStorage.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        PasswordHash passwordHash = this.passwordHasher.hash(password);
        UserId userId = UserId.random();
        Instant createdAt = CurrentTime.now();
        User user = new User(userId, createdAt, username);
        UserCreation creation = this.createUserStorage.create(user, passwordHash);
        return switch (creation) {
            case CREATED -> user;
            case USERNAME_TAKEN -> throw new UsernameTakenException(username);
        };
    }
}
