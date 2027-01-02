package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario that belongs to the system as a whole. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/entity_model.feature")
@SelectFile("docs/processes.feature")
@SelectFile("docs/quality.feature")
@SelectFile("docs/requirements.feature")
@SelectFile("docs/vision.feature")
class SystemConstraintsTest {
}
