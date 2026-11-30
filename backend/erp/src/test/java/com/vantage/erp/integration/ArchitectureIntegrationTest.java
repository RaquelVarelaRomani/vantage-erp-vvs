package com.vantage.erp.integration;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

class ArchitectureIntegrationTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.vantage.erp");
    }

    @Test
    @DisplayName("Arquitectura en capas - Los controladores no son accedidos por ninguna otra capa")
    void controllersShouldNotBeAccessedByAnyLayer() {
        ArchRule rule = layeredArchitecture()
                .consideringAllDependencies()
                .layer("Controller").definedBy("..controller..")
                .layer("Service").definedBy("..service..")
                .layer("Repository").definedBy("..repository..")
                .layer("Model").definedBy("..model..")
                .whereLayer("Controller").mayNotBeAccessedByAnyLayer();

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Dependencias entre capas - Los servicios no deben depender de los controladores")
    void servicesShouldNotDependOnControllers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..service..")
                .should().dependOnClassesThat().resideInAPackage("..controller..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Dependencias entre capas - Los controladores no deben acceder directamente a los repositorios")
    void controllersShouldNotDependDirectlyOnRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Convención de nombres y estereotipos - Las clases en ..controller.. deben terminar en Controller")
    void classesInControllerPackageShouldBeNamedController() {
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Controller");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Anotaciones Spring - Las clases en ..controller.. deben estar anotadas con @RestController")
    void classesInControllerPackageShouldBeAnnotatedWithRestController() {
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .and().areTopLevelClasses()
                .should().beAnnotatedWith(RestController.class);

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Convención de nombres - Las clases en ..service.. deben terminar en Service")
    void classesInServicePackageShouldBeNamedService() {
        ArchRule rule = classes()
                .that().resideInAPackage("..service..")
                .should().haveSimpleNameEndingWith("Service");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Anotaciones Spring - Las clases en ..service.. deben estar anotadas con @Service")
    void classesInServicePackageShouldBeAnnotatedWithService() {
        ArchRule rule = classes()
                .that().resideInAPackage("..service..")
                .should().beAnnotatedWith(Service.class);

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Anotaciones Spring - Las clases terminadas en Config deben estar anotadas con @Configuration")
    void configClassesShouldBeAnnotatedWithConfiguration() {
        ArchRule rule = classes()
                .that().resideInAPackage("..config..")
                .and().haveSimpleNameEndingWith("Config")
                .should().beAnnotatedWith(Configuration.class);

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Dependencias cíclicas - No deben existir ciclos entre paquetes de com.vantage.erp")
    void packagesShouldBeFreeOfCycles() {
        ArchRule rule = slices()
                .matching("com.vantage.erp.(*)..")
                .should().beFreeOfCycles();

        rule.check(importedClasses);
    }
}