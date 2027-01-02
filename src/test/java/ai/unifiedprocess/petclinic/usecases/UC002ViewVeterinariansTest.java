package ai.unifiedprocess.petclinic.usecases;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-002-view-veterinarians.feature")
@UseCase("UC-002")
public class UC002ViewVeterinariansTest {
}
