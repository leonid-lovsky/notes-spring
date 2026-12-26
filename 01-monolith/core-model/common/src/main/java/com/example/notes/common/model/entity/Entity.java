package com.example.notes.common.model.entity;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityId;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import com.example.notes.validation.Validatable;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@SuppressWarnings("java:S119")
public record Entity<T extends Record & Validatable, ID extends EntityId>(ID id, T attributes, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {

    private static final String ID_NULL_MESSAGE = "id must not be null";
    private static final String ATTRIBUTES_NULL_MESSAGE = "attributes must not be null";
    private static final String VERSION_NULL_MESSAGE = "version must not be null";
    private static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    private static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    private static final String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    public Entity {
        Objects.requireNonNull(id, ID_NULL_MESSAGE);
        Objects.requireNonNull(attributes, ATTRIBUTES_NULL_MESSAGE);
        Objects.requireNonNull(version, VERSION_NULL_MESSAGE);
        Objects.requireNonNull(createdAt, CREATED_AT_NULL_MESSAGE);
        Objects.requireNonNull(updatedAt, UPDATED_AT_NULL_MESSAGE);
        attributes.validate();
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt, createdAt));
        }
    }

    public Entity(ID id, T attributes, EntityCreatedAt createdAt) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt);
        this(id, attributes, EntityVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    public Entity<T, ID> with(T newAttributes, EntityUpdatedAt changedAt) {
        EntityUpdatedAt latestUpdatedAt = changedAt.laterOf(this.updatedAt);
        return new Entity<>(this.id, newAttributes, this.version, this.createdAt, latestUpdatedAt);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof Entity<?, ?> otherEntity
            && this.attributes.getClass() == otherEntity.attributes.getClass()
            && this.id.equals(otherEntity.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
