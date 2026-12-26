package com.example.notes.common.model.entity;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityId;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public abstract class Entity<I extends EntityId> {

    private final I id;
    private final EntityVersion version;
    private final EntityCreatedAt createdAt;
    private final EntityUpdatedAt updatedAt;

    protected Entity(I id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {
        this.id = Objects.requireNonNull(id, CommonConstants.ID_NULL_MESSAGE);
        this.version = Objects.requireNonNull(version, CommonConstants.VERSION_NULL_MESSAGE);
        this.createdAt = Objects.requireNonNull(createdAt, CommonConstants.CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, CommonConstants.UPDATED_AT_NULL_MESSAGE);
    }

    protected Entity(I id, EntityCreatedAt createdAt) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt.value());
        this(id, EntityVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    public final I id() {
        return this.id;
    }

    public final EntityVersion version() {
        return this.version;
    }

    public final EntityCreatedAt createdAt() {
        return this.createdAt;
    }

    public final EntityUpdatedAt updatedAt() {
        return this.updatedAt;
    }

    @Override
    public final boolean equals(@Nullable Object other) {
        return other instanceof Entity<?> otherEntity && this.id.equals(otherEntity.id);
    }

    @Override
    public final int hashCode() {
        return this.id.hashCode();
    }
}
