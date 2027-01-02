package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-010 View Application Error. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-010-view-application-error.feature")
@UseCase("UC-010")
class UC010ViewApplicationErrorTest {
}
