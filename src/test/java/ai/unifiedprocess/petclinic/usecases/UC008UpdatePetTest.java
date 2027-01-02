package ai.unifiedprocess.petclinic.usecases;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-008-update-pet.feature")
@UseCase("UC-008")
public class UC008UpdatePetTest {
}
