package ai.unifiedprocess.petclinic.usecases;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-003-register-new-owner.feature")
@UseCase("UC-003")
public class UC003RegisterNewOwnerTest {
}
