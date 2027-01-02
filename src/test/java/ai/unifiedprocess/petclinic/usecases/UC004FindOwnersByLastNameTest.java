package ai.unifiedprocess.petclinic.usecases;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-004-find-owners-by-last-name.feature")
@UseCase("UC-004")
public class UC004FindOwnersByLastNameTest {
}
