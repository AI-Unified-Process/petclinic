package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class ScenarioHooks {

    private final Database database;

    public ScenarioHooks(Database database) {
        this.database = database;
    }

    @Before
    public void startWithANewInstallation() {
        database.reset();
    }

    @After
    public void openTheDatabaseAgain() {
        if (!database.isAvailable()) {
            database.setAvailable(true);
        }
    }
}
