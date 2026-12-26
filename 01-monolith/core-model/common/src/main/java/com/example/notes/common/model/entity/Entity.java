package com.example.notes.common.model.entity;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityId;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import com.example.notes.validation.Validatable;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@SuppressWarnings("java:S119")
public abstract class Entity<T extends Validatable, ID extends EntityId> {

    private static final String ID_NULL_MESSAGE = "id must not be null";
    private static final String ATTRIBUTES_NULL_MESSAGE = "attributes must not be null";
    private static final String VERSION_NULL_MESSAGE = "version must not be null";
    private static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    private static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    private static final String ENTITY_AS_TEXT = "%s[id=%s, attributes=%s, version=%s, createdAt=%s, updatedAt=%s]";
    private static final String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    private final ID id;
    private final T attributes;
    private final EntityVersion version;
    private final EntityCreatedAt createdAt;
    private final EntityUpdatedAt updatedAt;

    protected Entity(ID id, T attributes, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {
        this.id = Objects.requireNonNull(id, ID_NULL_MESSAGE);
        this.attributes = Objects.requireNonNull(attributes, ATTRIBUTES_NULL_MESSAGE);
        this.version = Objects.requireNonNull(version, VERSION_NULL_MESSAGE);
        this.createdAt = Objects.requireNonNull(createdAt, CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, UPDATED_AT_NULL_MESSAGE);
        attributes.validate();
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt, createdAt));
        }
    }

    protected Entity(ID id, T attributes, EntityCreatedAt createdAt) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt);
        this(id, attributes, EntityVersion.INITIAL, createdAt, initialUpdatedAt);
    }

    protected Entity(Entity<T, ID> previous, T attributes, EntityUpdatedAt changedAt) {
        EntityUpdatedAt latestUpdatedAt = changedAt.laterOf(previous.updatedAt);
        this(previous.id, attributes, previous.version, previous.createdAt, latestUpdatedAt);
    }

    public final ID id() {
        return this.id;
    }

    protected final T attributes() {
        return this.attributes;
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
        return other instanceof Entity<?, ?> otherEntity
            && this.getClass() == otherEntity.getClass()
            && this.id.equals(otherEntity.id);
    }

    @Override
    public final int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public final String toString() {
        String typeName = this.getClass().getSimpleName();
        return ENTITY_AS_TEXT.formatted(typeName, this.id, this.attributes, this.version, this.createdAt, this.updatedAt);
    }
}
