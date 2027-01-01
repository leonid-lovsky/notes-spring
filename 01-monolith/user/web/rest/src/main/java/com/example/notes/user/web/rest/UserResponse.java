package com.example.notes.user.web.rest;

import com.example.notes.user.domain.User;

import java.time.Instant;
import java.util.UUID;

record UserResponse(UUID id, String username, Instant createdAt, Instant updatedAt) {

    static UserResponse from(User user) {
        return new UserResponse(user.id().value(), user.username().value(), user.createdAt().value(), user.updatedAt().value());
    }

    @Override
    public String toString() {
        return "UserResponse[hidden]";
    }
}
