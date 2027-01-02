package ai.unifiedprocess.petclinic.conventions;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/** NFR-010 and NFR-012. */
class ArchitectureTest {

    private static final String BASE = "ai.unifiedprocess.petclinic";

    /** The frame around the features: layout, welcome page, error view. Everything else is a feature. */
    private static final String SHELL = "shell";

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .withImportOption(location -> !location.contains("/database/"))
            .importPackages(BASE);

    @Test
    void featurePackagesContainExactlyUiAndDomain() {
        Set<String> packages = CLASSES.stream().map(JavaClass::getPackageName).collect(Collectors.toSet());
        Set<String> features = packages.stream()
                .filter(name -> name.startsWith(BASE + "."))
                .map(name -> name.substring(BASE.length() + 1).split("\\.")[0])
                .filter(name -> !name.equals(SHELL))
                .collect(Collectors.toSet());

        assertThat(features).isNotEmpty();
        Set<String> expected = features.stream()
                .flatMap(feature -> Set.of("ui", "domain").stream().map(part -> BASE + "." + feature + "." + part))
                .collect(Collectors.toSet());
        expected.add(BASE);
        expected.add(BASE + "." + SHELL);
        assertThat(packages).isEqualTo(expected);
    }

    @Test
    void noServiceDtoOrMapper() {
        noClasses().should().haveSimpleNameEndingWith("Service")
                .orShould().haveSimpleNameEndingWith("Dto").orShould().haveSimpleNameEndingWith("DTO")
                .orShould().haveSimpleNameEndingWith("Mapper")
                .orShould().beAnnotatedWith(org.springframework.stereotype.Service.class)
                .check(CLASSES);
    }

    @Test
    void domainDoesNotKnowTheUi() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..ui..", BASE + "." + SHELL, "com.vaadin..")
                .check(CLASSES);
    }

    @Test
    void everyWriteRunsInATransactionDeclaredOnARepositoryMethod() {
        List<JavaMethodCall> writes = CLASSES.stream()
                .flatMap(type -> type.getMethodCallsFromSelf().stream())
                .filter(call -> call.getTargetOwner().isEquivalentTo(DSLContext.class))
                .filter(call -> call.getName().matches("(insert|update|delete|merge|execute|batch|truncate).*"))
                .toList();

        assertThat(writes).isNotEmpty().allSatisfy(call -> {
            JavaCodeUnit origin = call.getOrigin();
            assertThat(origin.getOwner().isAnnotatedWith(Repository.class)).as(origin.getFullName()).isTrue();
            assertThat(origin.isAnnotatedWith(Transactional.class)).as(origin.getFullName()).isTrue();
            assertThat(origin.getAnnotationOfType(Transactional.class).readOnly()).as(origin.getFullName()).isFalse();
        });
    }

    @Test
    void noViewTouchesTransactionsOrTheDatabase() {
        noClasses().that().resideOutsideOfPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework.transaction..", "org.jooq..", "java.sql..", "javax.sql..")
                .check(CLASSES);
    }
}
