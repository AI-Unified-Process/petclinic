package ai.unifiedprocess.petclinic;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/** Runs every scenario of UC-004 Find Owners by Last Name. */
@Suite
@IncludeEngines("cucumber")
@SelectFile("docs/use_cases/UC-004-find-owners-by-last-name.feature")
@UseCase("UC-004")
class UC004FindOwnersByLastNameTest {
}
