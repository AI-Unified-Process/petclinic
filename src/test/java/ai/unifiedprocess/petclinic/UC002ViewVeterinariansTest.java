package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-002 View Veterinarians. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-002-view-veterinarians.feature")
@UseCase("UC-002")
class UC002ViewVeterinariansTest {
}
