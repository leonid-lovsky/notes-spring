package com.example.notes.core.web.rest;

import java.time.Instant;
import java.util.UUID;

record TestUser(UUID id, String username, Instant createdAt, Instant updatedAt) {

}
