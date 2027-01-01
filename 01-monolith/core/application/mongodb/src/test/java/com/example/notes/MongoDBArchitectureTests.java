package com.example.notes;

import com.example.notes.core.archunit.ApplicationCode;
import com.example.notes.core.archunit.ArchitectureRules;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;

@AnalyzeClasses(packages = "com.example.notes", importOptions = ApplicationCode.class)
class MongoDBArchitectureTests {

    @ArchTest
    static final ArchTests rules = ArchTests.in(ArchitectureRules.class);
}
