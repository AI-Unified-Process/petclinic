package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-001 View Welcome Page. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-001-view-welcome-page.feature")
@UseCase("UC-001")
class UC001ViewWelcomePageTest {
}
