package com.example.notes.common.model.entity;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

public interface Entity<I> {

    I id();

    EntityVersion version();

    EntityCreatedAt createdAt();

    EntityUpdatedAt updatedAt();
}
