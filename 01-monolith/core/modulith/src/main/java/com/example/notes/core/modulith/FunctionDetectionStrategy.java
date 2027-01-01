package com.example.notes.core.modulith;

import org.springframework.modulith.core.ApplicationModuleDetectionStrategy;
import org.springframework.modulith.core.ApplicationModuleInformation;
import org.springframework.modulith.core.JavaPackage;
import org.springframework.modulith.core.NamedInterfaces;

import java.util.stream.Stream;

class FunctionDetectionStrategy implements ApplicationModuleDetectionStrategy {

    private static final String SHARED_BY_ALL_FUNCTIONS = "core";

    @Override
    public Stream<JavaPackage> getModuleBasePackages(JavaPackage basePackage) {
        return ApplicationModuleDetectionStrategy.directSubPackage().getModuleBasePackages(basePackage);
    }

    @Override
    public NamedInterfaces detectNamedInterfaces(JavaPackage basePackage, ApplicationModuleInformation information) {
        NamedInterfaces.Builder openPackages = NamedInterfaces.builder(basePackage).recursive();
        if (basePackage.getLocalName().equals(SHARED_BY_ALL_FUNCTIONS)) {
            return openPackages.matching("**").build();
        }
        return openPackages.matching("domain", "service").build();
    }
}
