package com.example.notes.user.service.spring;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.storage.CreateUserStorage;

import java.util.UUID;

public record TestUsers(CreateUserStorage createUserStorage) {

    Username uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return new Username("Bob-" + uniquePart);
    }

    User newUser(Username username) {
        UUID userUuid = UUID.randomUUID();
        UserId userId = new UserId(userUuid);
        return new User(userId, username, UserTestConstants.USER_CREATED_AT);
    }

    public User createUser() {
        Username username = this.uniqueUsername();
        User user = this.newUser(username);
        this.createUserStorage.create(user, UserTestConstants.PASSWORD_HASH);
        return user;
    }
}
