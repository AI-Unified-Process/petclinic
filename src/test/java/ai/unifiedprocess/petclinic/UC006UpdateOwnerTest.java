package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-006 Update Owner. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-006-update-owner.feature")
@UseCase("UC-006")
class UC006UpdateOwnerTest {
}
