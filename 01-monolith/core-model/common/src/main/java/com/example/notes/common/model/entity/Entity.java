package com.example.notes.common.model.entity;

import com.example.notes.common.model.value.EntityCreatedAt;
import com.example.notes.common.model.value.EntityUpdatedAt;
import com.example.notes.common.model.value.EntityVersion;

public interface Entity<I> {

    I id();

    EntityVersion version();

    EntityCreatedAt createdAt();

    EntityUpdatedAt updatedAt();
}
