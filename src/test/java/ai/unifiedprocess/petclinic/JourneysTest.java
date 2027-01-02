package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

/** Runs every journey across use cases. */
@Suite
@IncludeEngines("cucumber")
@SelectDirectories("docs/test_cases")
class JourneysTest {
}
