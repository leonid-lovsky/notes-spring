package com.example.notes.core.archunit;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;

public class ApplicationCode implements ImportOption {

    private static final String TEST_FIXTURES = "test-fixtures";

    private final ImportOption withoutTests = Predefined.DO_NOT_INCLUDE_TESTS;

    @Override
    public boolean includes(Location location) {
        return this.withoutTests.includes(location) && !location.contains(TEST_FIXTURES);
    }
}
