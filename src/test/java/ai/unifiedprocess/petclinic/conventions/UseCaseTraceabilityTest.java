package ai.unifiedprocess.petclinic.conventions;

import ai.unifiedprocess.petclinic.usecases.UseCase;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;
import org.junit.platform.suite.api.SelectFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** NFR-006 and NFR-008: every use case specification maps to exactly one test class, which runs it. */
class UseCaseTraceabilityTest {

    @Test
    void everyUseCaseHasExactlyOneTestClass() throws IOException {
        Map<String, String> expected = new TreeMap<>();
        try (Stream<Path> files = Files.list(Path.of("docs/use_cases"))) {
            files.map(Path::toString).filter(file -> file.endsWith(".feature")).forEach(file ->
                    expected.put(file.replaceAll(".*(UC-\\d{3}).*", "$1"), file));
        }

        List<JavaClass> tests = new ClassFileImporter().importPackagesOf(UseCase.class).stream()
                .filter(test -> test.isAnnotatedWith(UseCase.class)).toList();

        assertThat(tests).allSatisfy(test -> assertThat(test.getSimpleName())
                .matches(id(test).replace("-", "") + "[A-Z]\\w*Test"));
        assertThat(tests).extracting(UseCaseTraceabilityTest::id).doesNotHaveDuplicates();
        assertThat(tests.stream().collect(Collectors.toMap(UseCaseTraceabilityTest::id,
                test -> test.getAnnotationOfType(SelectFile.class).value()))).isEqualTo(expected);
    }

    private static String id(JavaClass test) {
        return test.getAnnotationOfType(UseCase.class).value();
    }
}
