package com.example.notes.service;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.port.in.FindUserUseCase;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FindUserService implements FindUserUseCase {

    private final UserStorage userStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public FindUserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public Optional<User> findById(UserId id) {
        return this.userStorage.findById(id);
    }
}
