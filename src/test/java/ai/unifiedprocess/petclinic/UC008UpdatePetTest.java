package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-008 Update Pet. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-008-update-pet.feature")
@UseCase("UC-008")
class UC008UpdatePetTest {
}
