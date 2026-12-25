package com.example.notes.user.model.entity;

import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record User(UserId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, Username username) implements Entity<UserId> {

    public User {
        Objects.requireNonNull(id, CommonConstants.ID_NULL_MESSAGE);
        Objects.requireNonNull(version, CommonConstants.VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, CommonConstants.CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, CommonConstants.UPDATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }

    public User(UserId id, EntityCreatedAt createdAt, Username username) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt.value());
        this(id, EntityVersion.INITIAL, createdAt, initialUpdatedAt, username);
    }

    public NormalizedUsername normalizedUsername() {
        return this.username.normalized();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof User otherUser && this.id.equals(otherUser.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
