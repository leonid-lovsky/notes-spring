package com.example.notes.user.model.entity;

import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

public final class User extends Entity<UserAttributes, UserId> {

    public User(UserId id, Username username, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {
        UserAttributes attributes = new UserAttributes(username);
        super(id, attributes, version, createdAt, updatedAt);
    }

    public User(UserId id, Username username, EntityCreatedAt createdAt) {
        UserAttributes attributes = new UserAttributes(username);
        super(id, attributes, createdAt);
    }

    public Username username() {
        return this.attributes().username();
    }

    public NormalizedUsername normalizedUsername() {
        return this.username().normalized();
    }
}
