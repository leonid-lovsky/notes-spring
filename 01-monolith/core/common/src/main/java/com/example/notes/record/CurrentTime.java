package com.example.notes.record;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class CurrentTime {

    private CurrentTime() {

    }

    // milliseconds are the precision that every store keeps, so a stored date equals the one in memory
    public static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }
}
