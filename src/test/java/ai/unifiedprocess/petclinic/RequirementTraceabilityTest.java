package ai.unifiedprocess.petclinic;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static ai.unifiedprocess.petclinic.SpecDocuments.assertNoViolations;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Traceability sensor for {@code docs/requirements.feature} and
 * {@code docs/quality.feature}.
 *
 * <p>Every use case carries the requirements it realizes as tags. The tag is the
 * only place the link is written down, so there is no second copy to compare:
 * which use cases realize a requirement, and whether all of them are finished,
 * is a search for the tag.
 *
 * <ul>
 *   <li><strong>Referential integrity</strong> — every requirement tag names a
 *       {@code Rule:} of the catalogue.</li>
 *   <li><strong>Every functional requirement is realized</strong> by at least
 *       one use case, and every use case realizes at least one functional
 *       requirement. Non-functional requirements and constraints may stand
 *       without one: they shape how the system is built, not what a user does.</li>
 * </ul>
 */
@Tag("sensor")
class RequirementTraceabilityTest {

    private static final Path DOCS_DIR = Path.of("docs");
    private static final List<Path> CATALOGUES =
            List.of(DOCS_DIR.resolve("requirements.feature"), DOCS_DIR.resolve("quality.feature"));
    private static final Path USE_CASE_DIR = DOCS_DIR.resolve("use_cases");

    private static Set<String> catalogue;
    private static List<SpecDocuments.Spec> useCases;

    @BeforeAll
    static void loadCatalogueAndUseCases() throws IOException {
        catalogue = new LinkedHashSet<>();
        CATALOGUES.forEach(file -> catalogue.addAll(SpecDocuments.read(file).rules().keySet()));
        useCases = SpecDocuments.specsIn(USE_CASE_DIR, "UC-");
    }

    /** Without this, every check below would pass over an empty input set. */
    @Test
    void catalogueAndUseCasesAreDiscovered() {
        assertFalse(catalogue.isEmpty(), "No 'Rule: FR-NNN:' found in " + CATALOGUES);
        assertFalse(useCases.isEmpty(), "No use case specification found in " + USE_CASE_DIR.toAbsolutePath());
    }

    @Test
    void everyListedRequirementExists() {
        assertNoViolations("Use cases tagged with a requirement that is not in the catalogue",
                useCases.stream().flatMap(useCase -> useCase.requirements().stream()
                        .filter(id -> !catalogue.contains(id))
                        .map(id -> useCase.file() + " is tagged @" + id + ", which is no Rule in " + CATALOGUES)));
    }

    @Test
    void everyFunctionalRequirementIsRealized() {
        assertNoViolations("Functional requirements no use case realizes",
                catalogue.stream()
                        .filter(id -> id.startsWith("FR-"))
                        .filter(id -> useCases.stream().noneMatch(useCase -> useCase.requirements().contains(id)))
                        .map(id -> id + " is the tag of no use case."
                                + " Either a use case realizes it, or it is not a functional requirement"));
    }

    /**
     * The other direction: a use case that answers to no functional requirement
     * is behaviour nobody asked for, or a requirement nobody wrote down.
     */
    @Test
    void everyUseCaseRealizesAFunctionalRequirement() {
        assertNoViolations("Use cases realizing no functional requirement",
                useCases.stream()
                        .filter(useCase -> useCase.requirements().stream().noneMatch(id -> id.startsWith("FR-")))
                        .map(useCase -> useCase.file() + " carries no @FR-NNN tag"));
    }
}
