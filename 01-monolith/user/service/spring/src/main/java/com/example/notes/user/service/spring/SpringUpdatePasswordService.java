package com.example.notes.user.service.spring;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.UserUpdatedAt;
import com.example.notes.user.security.PasswordHasher;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.VerifyPasswordService;
import com.example.notes.user.service.WrongPasswordException;
import com.example.notes.user.storage.ReadUserStorage;
import com.example.notes.user.storage.UpdateUserStorage;
import com.example.notes.user.storage.UserUpdate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;

@Service
class SpringUpdatePasswordService implements UpdatePasswordService {

    private final ReadUserStorage readUserStorage;
    private final VerifyPasswordService verifyPasswordService;
    private final UpdateUserStorage updateUserStorage;
    private final PasswordHasher passwordHasher;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringUpdatePasswordService(ReadUserStorage readUserStorage, VerifyPasswordService verifyPasswordService, UpdateUserStorage updateUserStorage, PasswordHasher passwordHasher, InstantSource instantSource) {
        this.readUserStorage = readUserStorage;
        this.verifyPasswordService = verifyPasswordService;
        this.updateUserStorage = updateUserStorage;
        this.passwordHasher = passwordHasher;
        this.instantSource = instantSource;
    }

    @Override
    public Optional<User> update(UserId id, Password currentPassword, Password newPassword) {
        Optional<User> found = this.readUserStorage.readById(id);
        if (found.isEmpty()) {
            return found;
        }
        if (!this.verifyPasswordService.verify(id, currentPassword)) {
            throw new WrongPasswordException();
        }
        PasswordHash newPasswordHash = this.passwordHasher.hash(newPassword);
        Instant now = this.instantSource.instant();
        UserUpdatedAt updatedAt = new UserUpdatedAt(now);
        User updatedUser = found.get().withUpdatedAt(updatedAt);
        UserUpdate update = this.updateUserStorage.update(updatedUser, newPasswordHash);
        if (update == UserUpdate.OUTDATED) {
            return this.update(id, currentPassword, newPassword);
        }
        return this.readUserStorage.readById(id);
    }
}
