package com.example.notes.user.service;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.usecase.ReadUserUseCase;
import com.example.notes.user.storage.ReadUserPort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ReadUserService implements ReadUserUseCase {

    private final ReadUserPort readUserPort;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public ReadUserService(ReadUserPort readUserPort) {
        this.readUserPort = readUserPort;
    }

    @Override
    public Optional<User> readById(UserId id) {
        return this.readUserPort.readById(id);
    }
}
