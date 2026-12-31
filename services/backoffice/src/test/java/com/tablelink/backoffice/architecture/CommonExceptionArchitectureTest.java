package com.tablelink.backoffice.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

class CommonExceptionArchitectureTest {

    // 검증 대상 — 공통 업무 예외는 Java와 자체 패키지에만 의존한다.
    @Test
    void businessExceptionsRemainIndependentOfWeb() {

        // Given — 공통 예외 패키지의 운영 클래스를 읽는다.
        String exceptions =
                "com.tablelink.backoffice.common.exception";

        var imported = new ClassFileImporter()
                .withImportOption(
                        new ImportOption.DoNotIncludeTests()
                )
                .importPackages(exceptions);

        // When — Java와 공통 예외 패키지만 허용한다.
        var rule = classes()
                .that().resideInAPackage(exceptions + "..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "java..",
                        exceptions + ".."
                );

        // Then — HTTP 등 외부 의존성이 생기면 실패한다.
        rule.check(imported);
    }
}