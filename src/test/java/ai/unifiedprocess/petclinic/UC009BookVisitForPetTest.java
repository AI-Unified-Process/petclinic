package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-009 Book Visit for Pet. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-009-book-visit-for-pet.feature")
@UseCase("UC-009")
class UC009BookVisitForPetTest {
}
