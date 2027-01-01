package com.example.notes.user.service.spring;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.UserDeletionStarted;
import com.example.notes.user.storage.DeleteUserStorage;
import com.example.notes.user.storage.ReadUserStorage;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
class SpringDeleteUserService implements DeleteUserService {

    private final ReadUserStorage readUserStorage;
    private final DeleteUserStorage deleteUserStorage;
    private final ApplicationEventPublisher eventPublisher;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringDeleteUserService(ReadUserStorage readUserStorage, DeleteUserStorage deleteUserStorage, ApplicationEventPublisher eventPublisher) {
        this.readUserStorage = readUserStorage;
        this.deleteUserStorage = deleteUserStorage;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Optional<User> delete(UserId id) {
        Optional<User> found = this.readUserStorage.readById(id);
        if (found.isEmpty()) {
            return found;
        }
        UserDeletionStarted deletionStarted = new UserDeletionStarted(id);
        this.eventPublisher.publishEvent(deletionStarted);
        this.deleteUserStorage.delete(id);
        return found;
    }
}
