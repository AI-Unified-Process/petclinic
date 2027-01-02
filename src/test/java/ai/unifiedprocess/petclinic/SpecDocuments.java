package ai.unifiedprocess.petclinic;

import io.cucumber.gherkin.GherkinParser;
import io.cucumber.messages.types.Envelope;
import io.cucumber.messages.types.Feature;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.RuleChild;
import io.cucumber.messages.types.Scenario;
import io.cucumber.messages.types.Tag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toCollection;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The reading of {@code .feature} files that the traceability sensors share.
 *
 * <p>Gherkin has no field for an id, a status, or a link. The specification
 * keeps them as tags ({@code @UC-007 @status:Done @FR-014}) and as naming
 * conventions ({@code Rule: BR-001: …}, {@code Scenario: A3: … - variant}).
 * Both conventions are defined here and nowhere else.
 */
final class SpecDocuments {

    private static final Pattern RULE_NAME = Pattern.compile("^((?:BR|FR|NFR|C)-\\d{3}): .+$");
    /** {@code A1: Validation Errors - telephone "12"}: the flow is the part before the variant. */
    private static final Pattern FLOW_NAME = Pattern.compile("^(A\\d+: .+?)(?: - .*)?$");
    private static final String STATUS_TAG = "status:";

    private SpecDocuments() {
    }

    /**
     * One {@code .feature} file.
     *
     * @param tags  the feature's tags without the {@code @}
     * @param flows the alternative flows that have a scenario, such as {@code A1: Validation Errors}
     * @param rules the description of every {@code Rule:}, by its id
     */
    record Spec(Path file, Set<String> tags, Set<String> flows, Map<String, String> rules) {

        /** The {@code UC-NNN} or {@code TC-NNN} tag. */
        String id(String prefix) {
            return tags.stream().filter(tag -> tag.matches(prefix + "\\d{3}")).findFirst()
                    .orElseThrow(() -> new IllegalStateException(file + " has no @" + prefix + "NNN tag"));
        }

        String status() {
            return tagValues(STATUS_TAG).stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException(file + " has no @" + STATUS_TAG + "… tag"));
        }

        Set<String> requirements() {
            return tags.stream().filter(tag -> tag.matches("(?:FR|NFR|C)-\\d{3}"))
                    .collect(toCollection(LinkedHashSet::new));
        }

        Set<String> tagValues(String prefix) {
            return tags.stream().filter(tag -> tag.startsWith(prefix)).map(tag -> tag.substring(prefix.length()))
                    .collect(toCollection(LinkedHashSet::new));
        }
    }

    /**
     * The features in {@code directory} whose file name starts with
     * {@code prefix}, sorted by file name. A missing directory yields an empty
     * list; the callers' guard tests turn that into a failure.
     */
    static List<Spec> specsIn(Path directory, String prefix) throws IOException {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        List<Path> found;
        try (Stream<Path> files = Files.list(directory)) {
            found = files
                    .filter(file -> {
                        String name = file.getFileName().toString();
                        return name.startsWith(prefix) && name.endsWith(".feature");
                    })
                    .sorted(Comparator.comparing(Path::getFileName))
                    .toList();
        }
        return found.stream().map(SpecDocuments::read).toList();
    }

    static Spec read(Path file) {
        Feature feature = parse(file);
        Set<String> tags = feature.getTags().stream().map(Tag::getName).map(name -> name.substring(1))
                .collect(toCollection(LinkedHashSet::new));
        Set<String> flows = scenarios(feature).map(Scenario::getName).map(FLOW_NAME::matcher)
                .filter(Matcher::matches).map(matcher -> normalize(matcher.group(1)))
                .collect(toCollection(LinkedHashSet::new));
        Map<String, String> rules = new LinkedHashMap<>();
        feature.getChildren().stream().map(FeatureChild::getRule).flatMap(Optional::stream).forEach(rule -> {
            Matcher name = RULE_NAME.matcher(rule.getName());
            if (name.matches() && rules.put(name.group(1), rule.getDescription()) != null) {
                throw new IllegalStateException(file + " states " + name.group(1) + " twice");
            }
        });
        return new Spec(file, tags, flows, rules);
    }

    private static Feature parse(Path file) {
        GherkinParser parser = GherkinParser.builder()
                .includeSource(false).includePickles(false).includeGherkinDocument(true).build();
        try (Stream<Envelope> messages = parser.parse(file)) {
            List<Envelope> parsed = messages.toList();
            parsed.stream().map(Envelope::getParseError).flatMap(Optional::stream).findFirst().ifPresent(error -> {
                throw new IllegalStateException(file + " is no valid Gherkin: " + error.getMessage());
            });
            return parsed.stream().map(Envelope::getGherkinDocument).flatMap(Optional::stream)
                    .map(document -> document.getFeature().orElseThrow()).findFirst().orElseThrow();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }

    /** Every scenario, whether it stands under a rule or directly under the feature. */
    private static Stream<Scenario> scenarios(Feature feature) {
        return feature.getChildren().stream().flatMap(child -> Stream.concat(
                child.getScenario().stream(),
                child.getRule().stream().flatMap(rule -> rule.getChildren().stream())
                        .map(RuleChild::getScenario).flatMap(Optional::stream)));
    }

    /** Collapses the whitespace of wrapped lines. */
    static String normalize(String text) {
        return text.replaceAll("\\s+", " ").trim();
    }

    /**
     * Fails with every violation at once rather than stopping at the first, so
     * the report reads as a work list.
     */
    static void assertNoViolations(String headline, Stream<String> violations) {
        List<String> found = violations.toList();
        if (!found.isEmpty()) {
            fail(headline + " (" + found.size() + "):" + System.lineSeparator()
                    + found.stream().collect(joining(System.lineSeparator() + "  ", "  ", "")));
        }
    }
}
