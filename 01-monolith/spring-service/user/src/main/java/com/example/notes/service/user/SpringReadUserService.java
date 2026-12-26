package com.example.notes.service.user;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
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
    public Optional<Entity<User, UserId>> readById(UserId id) {
        return this.readUserStorage.readById(id);
    }
}
