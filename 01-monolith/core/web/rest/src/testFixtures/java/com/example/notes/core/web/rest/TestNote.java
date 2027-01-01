package com.example.notes.core.web.rest;

import java.time.Instant;
import java.util.UUID;

record TestNote(UUID id, Long version, String content, Instant createdAt, Instant updatedAt) {

}
