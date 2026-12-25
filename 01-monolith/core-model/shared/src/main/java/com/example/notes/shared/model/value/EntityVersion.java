package com.example.notes.shared.model.value;

import com.example.notes.shared.model.constant.SharedConstants;

import java.util.Objects;

public record EntityVersion(Long value) implements ValueObject<Long> {

    public static final EntityVersion INITIAL = new EntityVersion(0L);

    public EntityVersion {
        Objects.requireNonNull(value, SharedConstants.VERSION_NULL_MESSAGE);
    }
}
