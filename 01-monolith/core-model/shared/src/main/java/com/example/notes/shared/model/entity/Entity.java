package com.example.notes.shared.model.entity;

import com.example.notes.shared.model.value.EntityCreatedAt;
import com.example.notes.shared.model.value.EntityUpdatedAt;
import com.example.notes.shared.model.value.EntityVersion;

public interface Entity<I> {

    I id();

    EntityVersion version();

    EntityCreatedAt createdAt();

    EntityUpdatedAt updatedAt();
}
