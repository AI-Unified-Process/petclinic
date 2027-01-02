package ai.unifiedprocess.petclinic;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/** The rules about the structure of the code. Each one names the requirement that it enforces. */
@AnalyzeClasses(packages = ArchitectureTest.BASE, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    static final String BASE = "ai.unifiedprocess.petclinic";

    /** The generated jOOQ classes and the application class belong to no feature. */
    private static final DescribedPredicate<JavaClass> WRITTEN_FOR_A_FEATURE = DescribedPredicate.describe(
            "written for a feature",
            type -> !type.getPackageName().equals(BASE) && !type.getPackageName().startsWith(BASE + ".jooq"));

    private static final Pattern WRITE =
            Pattern.compile("(insert|update|delete|merge|truncate|batch|execute|load|transaction).*");

    /** NFR-010: every feature package has exactly the sub-packages ui and domain. */
    @ArchTest
    static void featuresHaveExactlyUiAndDomain(JavaClasses classes) {
        var subPackagesByFeature = classes.that(WRITTEN_FOR_A_FEATURE).stream()
                .map(type -> type.getPackageName().substring(BASE.length() + 1).split("\\.", 2))
                .collect(Collectors.groupingBy(path -> path[0],
                        Collectors.mapping(path -> path.length > 1 ? path[1] : "", Collectors.toSet())));
        assertThat(subPackagesByFeature).isNotEmpty();
        assertThat(subPackagesByFeature).allSatisfy(
                (feature, subPackages) -> assertThat(subPackages).isEqualTo(Set.of("ui", "domain")));
    }

    /** NFR-010: no service, DTO, or mapper classes. */
    @ArchTest
    static final ArchRule noServicesDtosOrMappers = noClasses().that(WRITTEN_FOR_A_FEATURE)
            .should().haveNameMatching("(?i).*(service|dto|mapper)(impl)?")
            .orShould().beAnnotatedWith(Service.class);

    /** NFR-010: the domain does not know the user interface. */
    @ArchTest
    static final ArchRule domainIsIndependentOfTheUi = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..ui..", "com.vaadin..");

    /** NFR-011: domain records carry no validation. */
    @ArchTest
    static final ArchRule domainHasNoValidation = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.validation..", "org.hibernate..");

    /** NFR-012: only repositories talk to the database. */
    @ArchTest
    static final ArchRule onlyRepositoriesUseTheDatabase = classes().that(WRITTEN_FOR_A_FEATURE)
            .and().areNotAnnotatedWith(Repository.class)
            .should().onlyDependOnClassesThat().resideOutsideOfPackages(
                    "org.jooq..", BASE + ".jooq..", "java.sql..", "javax.sql..", "org.springframework.jdbc..");

    /** NFR-012: no view opens or holds a transaction. */
    @ArchTest
    static final ArchRule transactionsAreDeclaredOnRepositoriesOnly = classes().that(WRITTEN_FOR_A_FEATURE)
            .and().areNotAnnotatedWith(Repository.class)
            .should().onlyDependOnClassesThat().resideOutsideOfPackages(
                    "org.springframework.transaction..", "jakarta.transaction..");

    /** NFR-012: every write runs in a transaction that its repository method declares. */
    @ArchTest
    static final ArchRule writesDeclareATransaction = methods()
            .that().areDeclaredInClassesThat().areAnnotatedWith(Repository.class)
            .should(declareATransactionForEveryWrite());

    /** C-004: no ORM and no JPA. */
    @ArchTest
    static final ArchRule noJpa = noClasses()
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.hibernate..");

    private static ArchCondition<JavaCodeUnit> declareATransactionForEveryWrite() {
        return new ArchCondition<>("be a public method with @Transactional if it writes") {
            @Override
            public void check(JavaCodeUnit method, ConditionEvents events) {
                var writes = method.getMethodCallsFromSelf().stream().anyMatch(ArchitectureTest::isWrite);
                var declaresTransaction = method.isAnnotatedWith(Transactional.class)
                        && method.getModifiers().contains(JavaModifier.PUBLIC);
                if (writes) {
                    events.add(new SimpleConditionEvent(method, declaresTransaction,
                            method.getFullName() + (declaresTransaction ? " declares" : " does not declare")
                                    + " a transaction"));
                }
            }
        };
    }

    private static boolean isWrite(JavaMethodCall call) {
        return call.getTargetOwner().isAssignableTo(DSLContext.class) && WRITE.matcher(call.getName()).matches();
    }
}
