package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-003 Register New Owner. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-003-register-new-owner.feature")
@UseCase("UC-003")
class UC003RegisterNewOwnerTest {
}
