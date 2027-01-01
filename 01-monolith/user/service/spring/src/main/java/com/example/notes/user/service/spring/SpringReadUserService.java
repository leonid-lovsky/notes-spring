package com.example.notes.user.service.spring;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.storage.ReadUserStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SpringReadUserService implements ReadUserService {

    private final ReadUserStorage readUserStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringReadUserService(ReadUserStorage readUserStorage) {
        this.readUserStorage = readUserStorage;
    }

    @Override
    public Optional<User> readById(UserId id) {
        return this.readUserStorage.readById(id);
    }
}
