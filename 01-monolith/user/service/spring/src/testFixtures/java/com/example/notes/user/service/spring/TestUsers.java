package com.example.notes.user.service.spring;

import java.time.Instant;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.storage.CreateUserStorage;

import java.util.UUID;

public record TestUsers(CreateUserStorage createUserStorage) {

    static final PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));

    Username uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return new Username("Bob-" + uniquePart);
    }

    User newUser(Username username) {
        UUID userUUID = UUID.randomUUID();
        UserId userId = new UserId(userUUID);
        return new User(userId, username, CREATED_AT);
    }

    public User createUser() {
        Username username = this.uniqueUsername();
        User user = this.newUser(username);
        this.createUserStorage.create(user, PASSWORD_HASH);
        return user;
    }
}
