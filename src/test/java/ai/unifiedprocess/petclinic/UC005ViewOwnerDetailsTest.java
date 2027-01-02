package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-005 View Owner Details. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-005-view-owner-details.feature")
@UseCase("UC-005")
class UC005ViewOwnerDetailsTest {
}
