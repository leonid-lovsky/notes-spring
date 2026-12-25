package com.example.notes.service.user;

import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.storage.CreateUserStorage;

import java.util.UUID;

public record TestUsers(CreateUserStorage createUserStorage) {

    Username uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return new Username("Bob-" + uniquePart);
    }

    User newUser(Username username) {
        UUID userUUID = UUID.randomUUID();
        UserId userId = new UserId(userUUID);
        return new User(userId, UserTestConstants.USER_CREATED_AT, username);
    }

    public User createUser() {
        Username username = this.uniqueUsername();
        User user = this.newUser(username);
        this.createUserStorage.create(user, UserTestConstants.PASSWORD_HASH);
        return user;
    }
}
