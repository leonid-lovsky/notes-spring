package com.example.notes.user.service.spring;

import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.PasswordHash;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface UserTestConstants {

    PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    UserCreatedAt USER_CREATED_AT = new UserCreatedAt(CREATED_AT);
}
