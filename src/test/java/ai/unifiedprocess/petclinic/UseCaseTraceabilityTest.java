package ai.unifiedprocess.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.SelectFile;

/** NFR-006 and NFR-008: every use case has one test class, and no feature is left out of the build. */
class UseCaseTraceabilityTest {

    private static final JavaClasses TESTS = new ClassFileImporter().importPackages("ai.unifiedprocess.petclinic");

    @Test
    void everyUseCaseHasExactlyOneTestClass() throws IOException {
        var expected = new TreeMap<String, String>();
        for (var feature : features("docs/use_cases")) {
            var title = Pattern.compile("Feature: (UC-\\d+) (.+)").matcher(Files.readString(feature));
            assertThat(title.find()).as(feature.toString()).isTrue();
            var name = new StringBuilder();
            for (var word : title.group(2).split("[^A-Za-z]+")) {
                name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
            expected.put(title.group(1), title.group(1).replace("-", "") + name + "Test " + feature);
        }
        var actual = new TreeMap<String, String>();
        for (var test : suites(UseCase.class)) {
            var previous = actual.put(test.getAnnotation(UseCase.class).value(),
                    test.getSimpleName() + " " + test.getAnnotation(SelectFile.class).value());
            assertThat(previous).as("second test class of " + test).isNull();
        }
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void everyFeatureIsExecuted() throws IOException {
        var selected = new ArrayList<Path>();
        for (var suite : suites(org.junit.platform.suite.api.Suite.class)) {
            Arrays.stream(suite.getAnnotationsByType(SelectFile.class)).map(file -> Path.of(file.value()))
                    .forEach(selected::add);
            if (suite.isAnnotationPresent(SelectDirectories.class)) {
                for (var directory : suite.getAnnotation(SelectDirectories.class).value()) {
                    selected.addAll(features(directory));
                }
            }
        }
        assertThat(selected).containsExactlyInAnyOrderElementsOf(features("docs"));
    }

    private static List<Path> features(String directory) throws IOException {
        try (Stream<Path> files = Files.walk(Path.of(directory))) {
            return files.filter(file -> file.toString().endsWith(".feature")).sorted().toList();
        }
    }

    private static List<Class<?>> suites(Class<? extends java.lang.annotation.Annotation> annotation) {
        return TESTS.stream().filter(c -> c.isAnnotatedWith(annotation))
                .<Class<?>>map(com.tngtech.archunit.core.domain.JavaClass::reflect).toList();
    }
}
