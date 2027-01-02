package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-007 Add Pet to Owner. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-007-add-pet-to-owner.feature")
@UseCase("UC-007")
class UC007AddPetToOwnerTest {
}
