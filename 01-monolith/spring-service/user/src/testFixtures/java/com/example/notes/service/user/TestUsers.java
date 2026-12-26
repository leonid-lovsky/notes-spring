package com.example.notes.service.user;

import com.example.notes.common.model.entity.Entity;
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

    Entity<User, UserId> newUser(Username username) {
        UUID userUUID = UUID.randomUUID();
        UserId userId = new UserId(userUUID);
        User attributes = new User(username);
        return new Entity<>(userId, attributes, UserTestConstants.USER_CREATED_AT);
    }

    public Entity<User, UserId> createUser() {
        Username username = this.uniqueUsername();
        Entity<User, UserId> user = this.newUser(username);
        this.createUserStorage.create(user, UserTestConstants.PASSWORD_HASH);
        return user;
    }
}
