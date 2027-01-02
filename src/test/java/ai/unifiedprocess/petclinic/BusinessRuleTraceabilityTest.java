package ai.unifiedprocess.petclinic;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ai.unifiedprocess.petclinic.SpecDocuments.assertNoViolations;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Traceability sensor for the business rules of {@code docs/use_cases/}.
 *
 * <p>Business rules are numbered per use case, so {@code BR-001} means nothing
 * outside its own file. A rule several use cases share is stated once, in the
 * use case that introduced it, and the others cite it qualified, as
 * {@code UC-007 BR-001}, adding only what differs for them. A rule that follows
 * from a requirement names it, and the requirement is the project-wide id the
 * rule is traced by. Nothing in Gherkin keeps these references honest: a
 * renumbered rule orphans every citation, and a copied rule drifts as soon as
 * one copy is edited. This sensor closes that loop, the way
 * {@link RequirementTraceabilityTest} closes the one between the catalogue and
 * the use cases.
 *
 * <p>What it checks:
 *
 * <ul>
 *   <li><strong>Citations resolve</strong> — every {@code UC-NNN BR-NNN} a use
 *       case cites names a rule that exists in that other use case.</li>
 *   <li><strong>Requirements are listed</strong> — every requirement a business
 *       rule names is on its use case's tags, so the
 *       trace from requirement to use case does not depend on reading rules.</li>
 *   <li><strong>A rule is stated once</strong> — no two use cases carry the same
 *       rule text; the second one cites the first.</li>
 * </ul>
 *
 * <p>Failures list every violation at once rather than stopping at the first,
 * so the report reads as a work list.
 */
@Tag("sensor")
class BusinessRuleTraceabilityTest {

    private static final Path USE_CASE_DIR = Path.of("docs", "use_cases");

    /** A {@code UC-NNN BR-NNN} citation, wherever it appears in prose. */
    private static final Pattern CITATION = Pattern.compile("(UC-\\d{3})[ \t]+(BR-\\d{3})");
    private static final Pattern REQUIREMENT_ID = Pattern.compile("(?<![A-Za-z])(?:FR|NFR|C)-\\d{3}");
    /** Shorter rule texts ("Applies on update as well.") are too generic to count as copies. */
    private static final int MIN_COPIED_TEXT = 40;

    private static Map<String, UseCase> useCases;

    /** One {@code Rule: BR-NNN:} of one use case: its description, not its scenarios. */
    private record Rule(String id, String body) {

        /** The rule's own statement: its body with citations and requirement links removed. */
        String statement() {
            String text = body.replaceAll("\\((?:(?:FR|NFR|C)-\\d{3}(?:, )?)+\\)", "");
            return SpecDocuments.normalize(CITATION.matcher(text).replaceAll(""));
        }
    }

    /** The parts of one {@code docs/use_cases/UC-NNN-*.feature} this sensor reads. */
    private record UseCase(String id, Set<String> requirements, Map<String, Rule> rules, Path file) {

        String location(Rule rule) {
            return id + " " + rule.id() + " (" + file + ")";
        }
    }

    @BeforeAll
    static void loadUseCases() throws IOException {
        useCases = readUseCases();
    }

    // --- Guard -----------------------------------------------------------------

    /**
     * Without this, a wrong working directory would make every check below pass
     * over an empty input set, a sensor that reports green because it is blind.
     */
    @Test
    void businessRulesAreDiscovered() {
        assertFalse(useCases.values().stream().allMatch(useCase -> useCase.rules().isEmpty()),
                "No 'Rule: BR-NNN:' found in " + USE_CASE_DIR.toAbsolutePath()
                        + " Tests must run with the project root as working directory");
    }

    // --- Citations resolve -----------------------------------------------------

    @Test
    void everyCitedRuleExists() {
        List<String> violations = new ArrayList<>();
        useCases.values().forEach(useCase -> useCase.rules().values().forEach(rule -> {
            Matcher citation = CITATION.matcher(rule.body());
            while (citation.find()) {
                UseCase cited = useCases.get(citation.group(1));
                if (cited == null) {
                    violations.add(useCase.location(rule) + " cites " + citation.group()
                            + ", but there is no " + USE_CASE_DIR + "/" + citation.group(1) + "-*.feature");
                } else if (!cited.rules().containsKey(citation.group(2))) {
                    violations.add(useCase.location(rule) + " cites " + citation.group()
                            + ", but " + cited.id() + " has no 'Rule: " + citation.group(2) + ":'");
                }
            }
        }));
        assertNoViolations("Business rules citing a rule that does not exist", violations.stream());
    }

    // --- Requirements are listed -----------------------------------------------

    @Test
    void everyRequirementARuleNamesIsListedByItsUseCase() {
        List<String> violations = new ArrayList<>();
        useCases.values().forEach(useCase -> useCase.rules().values().forEach(rule ->
                idsIn(REQUIREMENT_ID, rule.body()).stream()
                        .filter(id -> !useCase.requirements().contains(id))
                        .forEach(id -> violations.add(useCase.location(rule) + " names " + id
                                + ", but " + useCase.id() + " does not carry the tag @" + id))));
        assertNoViolations("Business rules naming a requirement their use case does not list", violations.stream());
    }

    // --- A rule is stated once -------------------------------------------------

    @Test
    void noRuleTextIsCopiedBetweenUseCases() {
        List<String> violations = new ArrayList<>();
        Map<String, String> firstStatedBy = new LinkedHashMap<>();
        useCases.values().forEach(useCase -> useCase.rules().values().forEach(rule -> {
            String statement = rule.statement().toLowerCase();
            if (statement.length() < MIN_COPIED_TEXT) {
                return;
            }
            String first = firstStatedBy.putIfAbsent(statement, useCase.id() + " " + rule.id());
            if (first != null && !first.startsWith(useCase.id())) {
                violations.add(useCase.location(rule) + " repeats the text of " + first
                        + "; state it once and cite '" + first + "'");
            }
        }));
        assertNoViolations("Business rules copied from another use case", violations.stream());
    }

    // --- Reading the use cases -------------------------------------------------

    private static Map<String, UseCase> readUseCases() throws IOException {
        Map<String, UseCase> parsed = new LinkedHashMap<>();
        for (SpecDocuments.Spec spec : SpecDocuments.specsIn(USE_CASE_DIR, "UC-")) {
            Map<String, Rule> rules = new LinkedHashMap<>();
            spec.rules().forEach((id, body) -> rules.put(id, new Rule(id, body)));
            parsed.put(spec.id("UC-"), new UseCase(spec.id("UC-"), spec.requirements(), rules, spec.file()));
        }
        return parsed;
    }

    // --- Helpers ---------------------------------------------------------------

    private static Set<String> idsIn(Pattern pattern, String text) {
        Set<String> found = new LinkedHashSet<>();
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            found.add(matcher.group());
        }
        return found;
    }

}
