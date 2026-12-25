package com.example.notes.service;

import com.example.notes.record.CurrentTime;
import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.in.CreateUserUseCase;
import com.example.notes.user.port.in.UsernameTakenException;
import com.example.notes.user.port.out.CreateUserPort;
import com.example.notes.user.port.out.PasswordHasher;
import com.example.notes.user.port.out.ReadUserPort;
import com.example.notes.user.port.out.UserCreation;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CreateUserService implements CreateUserUseCase {

    private final CreateUserPort createUserPort;
    private final ReadUserPort readUserPort;
    private final PasswordHasher passwordHasher;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public CreateUserService(CreateUserPort createUserPort, ReadUserPort readUserPort, PasswordHasher passwordHasher) {
        this.createUserPort = createUserPort;
        this.readUserPort = readUserPort;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public User create(Username username, Password password) {
        String normalizedUsername = username.normalized();
        if (this.readUserPort.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        PasswordHash passwordHash = this.passwordHasher.hash(password);
        UserId userId = UserId.random();
        Instant createdAt = CurrentTime.now();
        User user = new User(userId, createdAt, username);
        UserCreation creation = this.createUserPort.create(user, passwordHash);
        return switch (creation) {
            case CREATED -> user;
            case USERNAME_TAKEN -> throw new UsernameTakenException(username);
        };
    }
}
