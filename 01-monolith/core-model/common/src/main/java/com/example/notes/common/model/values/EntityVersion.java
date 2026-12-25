package com.example.notes.common.model.values;

import com.example.notes.common.model.constants.CommonConstants;

import java.util.Objects;

public record EntityVersion(Long value) implements ValueObject<Long> {

    public static final EntityVersion INITIAL = new EntityVersion(0L);

    public EntityVersion {
        Objects.requireNonNull(value, CommonConstants.VERSION_NULL_MESSAGE);
    }
}
