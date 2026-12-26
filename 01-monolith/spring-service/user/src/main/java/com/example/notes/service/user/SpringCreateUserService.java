package com.example.notes.service.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.storage.CreateUserStorage;
import com.example.notes.user.security.PasswordHasher;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UserCreation;
import com.example.notes.common.model.values.EntityCreatedAt;
import org.springframework.stereotype.Service;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.time.InstantSource;
import java.util.UUID;

@Service
public class SpringCreateUserService implements CreateUserService {

    private final CreateUserStorage createUserStorage;
    private final ReadUserStorage readUserStorage;
    private final PasswordHasher passwordHasher;
    private final IdGenerator idGenerator;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringCreateUserService(CreateUserStorage createUserStorage, ReadUserStorage readUserStorage, PasswordHasher passwordHasher, IdGenerator idGenerator, InstantSource instantSource) {
        this.createUserStorage = createUserStorage;
        this.readUserStorage = readUserStorage;
        this.passwordHasher = passwordHasher;
        this.idGenerator = idGenerator;
        this.instantSource = instantSource;
    }

    @Override
    public Entity<User, UserId> create(Username username, Password password) {
        NormalizedUsername normalizedUsername = username.normalized();
        if (this.readUserStorage.existsByNormalizedUsername(normalizedUsername)) {
            throw new UsernameTakenException(username);
        }
        PasswordHash passwordHash = this.passwordHasher.hash(password);
        UUID userUUID = this.idGenerator.generateId();
        UserId userId = new UserId(userUUID);
        Instant now = this.instantSource.instant();
        EntityCreatedAt createdAt = new EntityCreatedAt(now);
        User attributes = new User(username);
        Entity<User, UserId> user = new Entity<>(userId, attributes, createdAt);
        UserCreation creation = this.createUserStorage.create(user, passwordHash);
        if (creation == UserCreation.USERNAME_TAKEN) {
            throw new UsernameTakenException(username);
        }
        return user;
    }
}
