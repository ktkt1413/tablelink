package com.tablelink.backoffice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class OnboardingArchitectureTest {

    private static final String BASE_PACKAGE =
            "com.tablelink.backoffice.onboarding";

    private static final String PRESENTATION =
            BASE_PACKAGE + ".presentation..";

    private static final String APPLICATION =
            BASE_PACKAGE + ".application..";

    private static final String DOMAIN =
            BASE_PACKAGE + ".domain..";

    private static final String INFRASTRUCTURE =
            BASE_PACKAGE + ".infrastructure..";

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages(BASE_PACKAGE);
    }

    // 검증 대상 — Presentation은 Domain과 Infrastructure를 직접 참조할 수 없다.
    @Test
    void presentationMustNotDependOnDomainOrInfrastructure() {
        // Given — Presentation 계층을 검사 대상으로 지정한다.
        // When — Domain과 Infrastructure에 대한 의존을 금지한다.
        ArchRule rule = noClasses()
                .that().resideInAPackage(PRESENTATION)
                .should().dependOnClassesThat()
                .resideInAnyPackage(DOMAIN, INFRASTRUCTURE);

        // Then — 금지된 의존성이 존재하면 테스트가 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — Presentation은 서비스 구현체와 출력 Port를 직접 참조할 수 없다.
    @Test
    void presentationMustNotDependOnServicesOrOutputPorts() {
        // Given — Presentation 계층을 검사 대상으로 지정한다.
        // When — 서비스 구현체와 출력 Port에 대한 의존을 금지한다.
        ArchRule rule = noClasses()
                .that().resideInAPackage(PRESENTATION)
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        BASE_PACKAGE + ".application.service..",
                        BASE_PACKAGE + ".application.port.out.."
                );

        // Then — 계층 접근 규칙을 위반하면 테스트가 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — Application은 Presentation과 Infrastructure에 의존할 수 없다.
    @Test
    void applicationMustNotDependOnPresentationOrInfrastructure() {
        // Given — Application 계층을 검사 대상으로 지정한다.
        // When — Presentation과 Infrastructure에 대한 의존을 금지한다.
        ArchRule rule = noClasses()
                .that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat()
                .resideInAnyPackage(PRESENTATION, INFRASTRUCTURE);

        // Then — 금지된 계층을 참조하면 테스트가 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — Application은 영속성 및 외부 연동 기술을 직접 참조할 수 없다.
    @Test
    void applicationMustNotDependOnExternalTechnologies() {
        // Given — Application 계층을 검사 대상으로 지정한다.
        // When — 외부 기술 관련 패키지에 대한 의존을 금지한다.
        ArchRule rule = noClasses()
                .that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "jakarta.persistence..",
                        "org.hibernate..",
                        "org.springframework.data..",
                        "com.querydsl..",
                        "feign..",
                        "org.springframework.cloud.openfeign..",
                        "org.springframework.kafka..",
                        "org.apache.kafka.."
                );

        // Then — 외부 기술을 직접 참조하면 테스트가 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — Domain은 Java 표준 라이브러리와 자체 Domain에만 의존한다.
    @Test
    void domainMustRemainPureJava() {
        // Given — Domain 계층을 검사 대상으로 지정한다.
        // When — Java와 Domain 패키지에 대한 의존만 허용한다.
        ArchRule rule = classes()
                .that().resideInAPackage(DOMAIN)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "java..",
                        DOMAIN
                );

        // Then — 외부 프레임워크나 다른 계층을 참조하면 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — Infrastructure는 Presentation을 직접 참조할 수 없다.
    @Test
    void infrastructureMustNotDependOnPresentation() {
        // Given — Infrastructure 계층을 검사 대상으로 지정한다.
        // When — Presentation 계층에 대한 의존을 금지한다.
        ArchRule rule = noClasses()
                .that().resideInAPackage(INFRASTRUCTURE)
                .should().dependOnClassesThat()
                .resideInAPackage(PRESENTATION);

        // Then — Controller나 Presentation DTO를 참조하면 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — 입력 Port는 인터페이스로 정의되어야 한다.
    @Test
    void inputPortsMustBeInterfaces() {
        // Given — UseCase 이름으로 끝나는 입력 Port를 검사한다.
        // When — 인터페이스로 선언하도록 규칙을 정의한다.
        ArchRule rule = classes()
                .that().resideInAPackage(BASE_PACKAGE + ".application.port.in..")
                .and().haveSimpleNameEndingWith("UseCase")
                .should().beInterfaces();

        // Then — 일반 클래스로 선언된 UseCase가 있으면 실패한다.
        rule.check(importedClasses);
    }

    // 검증 대상 — 출력 Port는 인터페이스로 정의되어야 한다.
    @Test
    void outputPortsMustBeInterfaces() {
        // Given — Port 이름으로 끝나는 출력 Port를 검사한다.
        // When — 인터페이스로 선언하도록 규칙을 정의한다.
        ArchRule rule = classes()
                .that().resideInAPackage(BASE_PACKAGE + ".application.port.out..")
                .and().haveSimpleNameEndingWith("Port")
                .should().beInterfaces();

        // Then — 일반 클래스로 선언된 Port가 있으면 실패한다.
        rule.check(importedClasses);
    }
}