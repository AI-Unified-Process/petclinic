package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.springframework.context.ApplicationContext;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Two users save at the same moment. A lock on the table holds both inserts back until both users have passed the check
 * of the form, so the collision happens in every run.
 */
public class SimultaneousSaveSteps {

    private final ApplicationContext context;
    private final Database database;

    private String petName;
    private String ownerName;
    private List<Map<String, String>> messagesOfBothUsers;

    public SimultaneousSaveSteps(ApplicationContext context, Database database) {
        this.context = context;
        this.database = database;
    }

    @Given("two clinic users are adding a pet with the name {string} to {string}")
    public void twoUsersAreAddingAPet(String pet, String owner) {
        petName = pet;
        ownerName = owner;
    }

    @When("both save at the same moment")
    public void bothSaveAtTheSameMoment() throws Exception {
        try (var connection = database.connect(database.name()); var users = Executors.newFixedThreadPool(2)) {
            connection.setAutoCommit(false);
            var gate = DSL.using(connection, SQLDialect.POSTGRES);
            gate.execute("LOCK TABLE pets IN SHARE MODE");
            var first = users.submit(addPet());
            var second = users.submit(addPet());
            try {
                await().atMost(Duration.ofSeconds(20)).until(() -> waitingInserts() == 2);
            } finally {
                connection.commit();
            }
            messagesOfBothUsers = List.of(first.get(), second.get());
        }
    }

    /** One user from opening the form to the messages after the save. */
    private Callable<Map<String, String>> addPet() {
        return () -> {
            var desk = new Desk(context);
            try {
                var window = desk.window();
                window.open(Screen.ADD_PET.address(database.ownerId(ownerName)));
                window.fill(Map.of("Name", petName, "Birth Date", "2020-02-02", "Type", "dog"));
                window.save();
                return window.messages();
            } finally {
                desk.close();
            }
        };
    }

    private int waitingInserts() {
        return database.dsl()
                .fetchSingle("SELECT count(*) FROM pg_locks WHERE relation = 'pets'::regclass AND NOT granted")
                .get(0, int.class);
    }

    @Then("one of the two users sees the Name reported as already used by this owner")
    public void oneOfTheTwoUsersSeesTheMessage() {
        assertThat(messagesOfBothUsers)
                .containsExactlyInAnyOrder(Map.of(), Map.of("Name", "is already in use"));
    }
}
