package com.example.notes.user.service.spring;

import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.UserUpdatedAt;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.UpdateUsernameService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UpdateUserStorage;
import com.example.notes.user.storage.UserUpdate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;

@Service
class SpringUpdateUsernameService implements UpdateUsernameService {

    private final ReadUserStorage readUserStorage;
    private final ReadPasswordHashStorage readPasswordHashStorage;
    private final UpdateUserStorage updateUserStorage;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringUpdateUsernameService(ReadUserStorage readUserStorage, ReadPasswordHashStorage readPasswordHashStorage, UpdateUserStorage updateUserStorage, InstantSource instantSource) {
        this.readUserStorage = readUserStorage;
        this.readPasswordHashStorage = readPasswordHashStorage;
        this.updateUserStorage = updateUserStorage;
        this.instantSource = instantSource;
    }

    @Override
    public Optional<User> update(UserId id, Username username) {
        Optional<User> found = this.readUserStorage.readById(id);
        Optional<PasswordHash> passwordHash = this.readPasswordHashStorage.readByUserId(id);
        if (found.isEmpty() || passwordHash.isEmpty()) {
            return Optional.empty();
        }
        Instant now = this.instantSource.instant();
        UserUpdatedAt updatedAt = new UserUpdatedAt(now);
        User renamedUser = found.get().withUsername(username, updatedAt);
        UserUpdate update = this.updateUserStorage.update(renamedUser, passwordHash.get());
        if (update == UserUpdate.USERNAME_TAKEN) {
            throw new UsernameTakenException(username);
        }
        if (update == UserUpdate.OUTDATED) {
            return this.update(id, username);
        }
        return this.readUserStorage.readById(id);
    }
}
