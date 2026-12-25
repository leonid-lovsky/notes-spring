package com.example.notes.service.user;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.user.model.values.PasswordHash;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface UserTestConstants {

    PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    EntityCreatedAt USER_CREATED_AT = new EntityCreatedAt(CREATED_AT);
}
