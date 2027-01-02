package ai.unifiedprocess.petclinic.acceptance;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

/**
 * Runs every scenario of the specification. One feature alone:
 * {@code ./mvnw test -Dtest=FeaturesTest -Dcucumber.features=docs/features/book_visit.feature}
 */
@Suite
@IncludeEngines("cucumber")
@SelectDirectories("docs/features")
public class FeaturesTest {
}
