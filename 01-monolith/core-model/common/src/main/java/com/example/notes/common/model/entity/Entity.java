package com.example.notes.common.model.entity;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityId;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@SuppressWarnings("java:S119")
public abstract class Entity<ID extends EntityId> {

    private static final String ID_NULL_MESSAGE = "id must not be null";
    private static final String VERSION_NULL_MESSAGE = "version must not be null";
    private static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    private static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    private static final String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    private final ID id;
    private final EntityVersion version;
    private final EntityCreatedAt createdAt;
    private final EntityUpdatedAt updatedAt;

    protected Entity(ID id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {
        this.id = Objects.requireNonNull(id, ID_NULL_MESSAGE);
        this.version = Objects.requireNonNull(version, VERSION_NULL_MESSAGE);
        this.createdAt = Objects.requireNonNull(createdAt, CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, UPDATED_AT_NULL_MESSAGE);
        if (updatedAt.value().isBefore(createdAt.value())) {
            throw new IllegalArgumentException(UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt, createdAt));
        }
    }

    protected Entity(ID id, EntityCreatedAt createdAt) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt.value());
        this(id, EntityVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    protected Entity(Entity<ID> previous, EntityUpdatedAt changedAt) {
        EntityUpdatedAt latestUpdatedAt = changedAt.laterOf(previous.updatedAt);
        this(previous.id, previous.version, previous.createdAt, latestUpdatedAt);
    }

    public final ID id() {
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
        return other instanceof Entity<?> otherEntity
            && this.getClass() == otherEntity.getClass()
            && this.id.equals(otherEntity.id);
    }

    @Override
    public final int hashCode() {
        return this.id.hashCode();
    }
}
