package com.example.notes.note.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

final class CurrentTime {

    private CurrentTime() {

    }

    // milliseconds are the precision that every store keeps, so a stored date equals the one in memory
    static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }
}
