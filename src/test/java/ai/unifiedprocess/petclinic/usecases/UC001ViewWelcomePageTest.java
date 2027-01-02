package ai.unifiedprocess.petclinic.usecases;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-001-view-welcome-page.feature")
@UseCase("UC-001")
public class UC001ViewWelcomePageTest {
}
