package com.example.notes.core.archunit;

import org.jmolecules.ddd.types.AggregateRoot;
import org.jmolecules.ddd.types.Identifier;
import org.jmolecules.ddd.types.ValueObject;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.UUID;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noConstructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

public class ArchitectureRules {

    private static final String APPLICATION = "com.example.notes.";
    private static final String DOMAIN = APPLICATION + "*.domain";
    private static final String EXCEPTION = APPLICATION + "*.exception";
    private static final String SERVICE = APPLICATION + "*.service";
    private static final String STORAGE = APPLICATION + "*.storage";
    private static final String SECURITY = APPLICATION + "*.security";
    private static final String[] CORE = {DOMAIN, EXCEPTION, SERVICE, STORAGE, SECURITY};

    @ArchTest
    static final ArchRule coreUsesNoLibrary = classes().that().resideInAnyPackage(CORE)
        .should().onlyDependOnClassesThat().resideInAnyPackage(DOMAIN, EXCEPTION, SERVICE, STORAGE, SECURITY, "java..", "org.jspecify..", "org.jmolecules..");

    @ArchTest
    static final ArchRule coreTakesNoTimeAndNoIdentifierByItself = noClasses().that().resideInAnyPackage(CORE)
        .should().callMethod(Instant.class, "now")
        .orShould().callMethod(UUID.class, "randomUUID");

    @ArchTest
    static final ArchRule domainKnowsNoOtherLayer = noClasses().that().resideInAPackage(DOMAIN)
        .should().dependOnClassesThat().resideInAnyPackage(APPLICATION + "*.service..", APPLICATION + "*.storage..", APPLICATION + "*.security..", APPLICATION + "*.web..");

    @ArchTest
    static final ArchRule pagesReachNoStorage = noClasses().that().resideInAPackage(APPLICATION + "*.web..")
        .should().dependOnClassesThat().resideInAnyPackage(APPLICATION + "*.storage..", APPLICATION + "*.security..");

    @ArchTest
    static final ArchRule usersKnowNoNotes = noClasses().that().resideInAPackage(APPLICATION + "user..")
        .should().dependOnClassesThat().resideInAPackage(APPLICATION + "note..");

    @ArchTest
    static final ArchRule onlyTheListenerOfNotesKnowsUsers = noClasses().that().resideInAPackage(APPLICATION + "note..")
        .and().resideOutsideOfPackage(APPLICATION + "note.listener..")
        .should().dependOnClassesThat().resideInAPackage(APPLICATION + "user..");

    @ArchTest
    static final ArchRule modelsAreRecords = classes().that().areAssignableTo(AggregateRoot.class)
        .or().areAssignableTo(ValueObject.class)
        .or().areAssignableTo(Identifier.class)
        .and().areNotInterfaces()
        .should().beRecords();

    @ArchTest
    static final ArchRule modelsFollowDomainDrivenDesign = JMoleculesDddRules.all();

    @ArchTest
    static final ArchRule implementationsAreHidden = noClasses().that().resideInAnyPackage(APPLICATION + "*.service.spring", APPLICATION + "*.listener.spring", APPLICATION + "*.security.spring", APPLICATION + "*.storage.*")
        .should().bePublic();

    @ArchTest
    static final ArchRule nothingIsInjectedIntoAField = noFields().should().beAnnotatedWith(Autowired.class);

    @ArchTest
    static final ArchRule thereAreNoPrivateMethods = noMethods().that().doNotHaveModifier(JavaModifier.SYNTHETIC)
        .should().bePrivate();

    @ArchTest
    static final ArchRule thereAreNoPrivateConstructors = noConstructors().that().areDeclaredInClassesThat().areNotEnums()
        .should().bePrivate();

    @ArchTest
    static final ArchRule packagesHaveNoCircles = slices().matching(APPLICATION + "(**)").should().beFreeOfCycles();
}
