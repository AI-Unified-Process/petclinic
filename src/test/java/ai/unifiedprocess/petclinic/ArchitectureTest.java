package ai.unifiedprocess.petclinic;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** NFR-010, NFR-012, and the part of C-003 and C-004 that is about structure. */
class ArchitectureTest {

    private static final String ROOT = "ai.unifiedprocess.petclinic";
    private static final JavaClasses APPLICATION = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT)
            .that(describe("are not generated", type -> !type.getPackageName().startsWith(ROOT + ".jooq")));

    @Test
    void everyFeaturePackageHasExactlyUiAndDomain() {
        var features = new TreeMap<String, Set<String>>();
        for (var type : APPLICATION) {
            if (!type.getPackageName().equals(ROOT)) {
                var parts = type.getPackageName().substring(ROOT.length() + 1).split("\\.", 2);
                features.computeIfAbsent(parts[0], _ -> new TreeSet<>()).add(parts.length == 1 ? "" : parts[1]);
            }
        }
        assertThat(features).isNotEmpty()
                .allSatisfy((_, packages) -> assertThat(packages).containsExactly("domain", "ui"));
    }

    @Test
    void noServiceDtoOrMapperClasses() {
        noClasses().should().haveNameMatching("(?i).*(Service|ServiceImpl|DTO|Mapper)")
                .orShould().beAnnotatedWith("org.springframework.stereotype.Service")
                .check(APPLICATION);
    }

    @Test
    void domainDoesNotKnowTheUserInterface() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..ui..", "com.vaadin..")
                .check(APPLICATION);
    }

    @Test
    void viewsKnowNeitherSqlNorTransactions() {
        noClasses().that().resideInAPackage("..ui..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.jooq..", ROOT + ".jooq..", "java.sql..", "org.springframework.jdbc..",
                        "org.springframework.transaction..")
                .check(APPLICATION);
    }

    @Test
    void onlyRepositoriesUseTheDatabase() {
        noClasses().that().areNotAnnotatedWith(Repository.class)
                .should().dependOnClassesThat().areAssignableTo(DSLContext.class)
                .check(APPLICATION);
    }

    @Test
    void everyWriteRunsInADeclaredTransaction() {
        methods().that(describe("write to the database", ArchitectureTest::writes))
                .should().beAnnotatedWith(Transactional.class)
                .andShould().bePublic()
                .check(APPLICATION);
    }

    private static boolean writes(JavaMethod method) {
        return method.getMethodCallsFromSelf().stream().anyMatch(call ->
                call.getTargetOwner().isAssignableTo(DSLContext.class)
                        && call.getName().matches("(insert|update|delete|merge|truncate|execute|batch|store).*"));
    }
}
