package com.example.notes.core.modulith;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

public abstract class ModularityTests {

    private static final String APPLICATION = "com.example.notes";
    private static final String TEST_FIXTURES = "test-fixtures";

    @Test
    void functionsKeepTheirBoundaries() {
        ApplicationModules functions = ApplicationModules.of(APPLICATION);

        functions.verify();
    }

    @Test
    void functionsAreDrawnWithoutTheirTests() {
        ApplicationModules functions = ApplicationModules.of(APPLICATION, location -> !location.contains(TEST_FIXTURES));
        Documenter documenter = new Documenter(functions);

        documenter.writeDocumentation();
    }
}
