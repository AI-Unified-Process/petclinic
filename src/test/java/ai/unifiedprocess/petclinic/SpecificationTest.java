package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** The features that belong to no single use case. Each use case has its own suite in {@code usecases}. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/entity_model.feature")
@SelectFile("docs/processes.feature")
@SelectFile("docs/quality.feature")
@SelectFile("docs/requirements.feature")
@SelectFile("docs/vision.feature")
@SelectDirectories("docs/test_cases")
public class SpecificationTest {
}
