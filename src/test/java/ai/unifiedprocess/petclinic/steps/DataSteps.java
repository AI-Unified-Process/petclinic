package ai.unifiedprocess.petclinic.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ai.unifiedprocess.petclinic.steps.Values.date;
import static ai.unifiedprocess.petclinic.steps.Values.names;
import static ai.unifiedprocess.petclinic.steps.Values.pairs;
import static ai.unifiedprocess.petclinic.steps.Values.rows;
import static org.assertj.core.api.Assertions.assertThat;

/** What is on record, before and after. */
public class DataSteps {

    private final ClinicDatabase clinic;
    private final Browser browser;

    public DataSteps(ClinicDatabase clinic, Browser browser) {
        this.clinic = clinic;
        this.browser = browser;
    }

    @Before
    public void start() {
        clinic.reset();
        browser.start();
    }

    @After
    public void stop() {
        browser.stop();
        clinic.makeReadable();
    }

    // ---- given: reference data

    /** The data the application ships with; {@link #start()} restored it, so this only makes sure that it is there. */
    @Given("the clinic's reference data is on record")
    public void referenceData() {
        ClinicDatabase.TABLES.forEach(table ->
                assertThat(clinic.snapshot().get(table)).as("reference data in %s", table).isNotEmpty());
    }

    @Given("the pet types {string} are configured")
    public void petTypes(String types) {
        List<String> configured = names(types);
        List<String> current = clinic.jdbc.queryForList("select name from types", String.class);
        configured.stream().filter(type -> !current.contains(type))
                .forEach(type -> clinic.jdbc.update("insert into types (name) values (?)", type));
        current.stream().filter(type -> !configured.contains(type))
                .forEach(type -> clinic.jdbc.update("delete from types where name = ?", type));
        clinic.prepared();
    }

    @Given("these veterinarians are on record:")
    public void veterinarians(DataTable table) {
        clinic.removeVets();
        rows(table).forEach(vet -> clinic.vet(vet.get(0), vet.get(1), names(vet.get(2))));
        clinic.prepared();
    }

    @Given("no veterinarian is on record")
    public void noVeterinarian() {
        clinic.removeVets();
        clinic.prepared();
    }

    @Given("the veterinarian {string} {string} with the specialties {string} is on record")
    public void veterinarian(String firstName, String lastName, String specialties) {
        clinic.vet(firstName, lastName, names(specialties));
        clinic.prepared();
    }

    @Given("{int} more veterinarians are on record")
    public void moreVeterinarians(int count) {
        for (int i = 1; i <= count; i++) {
            clinic.vet("Vet" + i, "Numbered" + i, List.of());
        }
        clinic.prepared();
    }

    @Given("^the (owners|veterinarians) cannot be read from the database$")
    public void unreadable(String data) {
        clinic.makeUnreadable(data.equals("owners") ? "owners" : "vets");
    }

    // ---- given: owners, pets, visits

    @Given("exactly these owners are on record:")
    public void exactlyTheseOwners(DataTable table) {
        clinic.removeOwnersExcept(null);
        rows(table).forEach(owner -> {
            String name = owner.get(0) + " " + owner.get(1);
            clinic.owner(name, owner.get(2), owner.get(3), owner.get(4));
            names(owner.get(5)).forEach(pet -> clinic.pet(pet, LocalDate.of(2020, 1, 1), "cat", name));
        });
        clinic.prepared();
    }

    @Given("the owner {string}, {string}, {string}, {string} is on record")
    public void owner(String name, String address, String city, String telephone) {
        clinic.owner(name, address, city, telephone);
        clinic.prepared();
    }

    @Given("{string} is the only owner on record")
    public void onlyOwner(String name) {
        clinic.removeOwnersExcept(name);
        clinic.prepared();
    }

    @Given("no owner is on record")
    public void noOwner() {
        clinic.removeOwnersExcept(null);
        clinic.prepared();
    }

    @Given("{string} is the only owner whose last name starts with {string}")
    public void onlyOwnerStartingWith(String name, String start) {
        assertThat(ownersStartingWith(start)).containsExactly(name);
    }

    @Given("no owner's last name starts with {string}")
    public void noOwnerStartingWith(String start) {
        assertThat(ownersStartingWith(start)).isEmpty();
    }

    private List<String> ownersStartingWith(String start) {
        return clinic.jdbc.queryForList(
                "select first_name || ' ' || last_name from owners where starts_with(lower(last_name), lower(?))",
                String.class, start);
    }

    @Given("{string} owns exactly these pets:")
    public void exactlyThesePets(String owner, DataTable table) {
        clinic.removePets(owner);
        rows(table).forEach(pet -> clinic.pet(pet.get(0), date(pet.get(1)), pet.get(2), owner));
        clinic.prepared();
    }

    @Given("^\"([^\"]*)\" also owns the pet \"([^\"]*)\", a (\\w+) born on (\\S+)$")
    public void alsoOwns(String owner, String pet, String type, String birthDate) {
        clinic.pet(pet, date(birthDate), type, owner);
        clinic.prepared();
    }

    @Given("the pet {string} of {string} has exactly these visits:")
    public void exactlyTheseVisits(String pet, String owner, DataTable table) {
        clinic.jdbc.update("delete from visits where pet_id = ?", clinic.petId(pet, owner));
        theseVisitsAreBooked(pet, owner, table);
    }

    @Given("these visits are booked for the pet {string} of {string} in this order:")
    public void theseVisitsAreBooked(String pet, String owner, DataTable table) {
        int petId = clinic.petId(pet, owner);
        rows(table).forEach(visit -> clinic.visit(date(visit.get(0)), visit.get(1), petId));
        clinic.prepared();
    }

    // ---- another clinic user

    @Given("another Clinic User changes {string} to {string}, {string}, {string}, {string}")
    public void anotherUserChangesOwner(String name, String newName, String address, String city, String telephone) {
        String[] parts = newName.split(" ", 2);
        assertThat(clinic.jdbc.update("""
                        update owners set first_name = ?, last_name = ?, address = ?, city = ?, telephone = ?
                        where id = ?""",
                parts[0], parts[1], address, city, telephone, clinic.ownerId(name))).isEqualTo(1);
        clinic.prepared();
    }

    @Given("^another Clinic User changes the pet \"([^\"]*)\" of \"([^\"]*)\" to \"([^\"]*)\", a (\\w+) born on (\\S+)$")
    public void anotherUserChangesPet(String pet, String owner, String newName, String type, String birthDate) {
        assertThat(clinic.jdbc.update("update pets set name = ?, type_id = ?, birth_date = ? where id = ?",
                newName, clinic.typeId(type), date(birthDate), clinic.petId(pet, owner))).isEqualTo(1);
        clinic.prepared();
    }

    /**
     * The other user's transaction has written the name but not committed it when this user submits: the form's check
     * cannot see it, and the write waits for the other transaction.
     */
    @When("the Clinic User submits the form while another Clinic User records the pet {string} for {string}")
    public void submitMeanwhile(String pet, String owner) throws Exception {
        try (Connection other = clinic.dataSource.getConnection()) {
            other.setAutoCommit(false);
            try (var insert = other.prepareStatement(
                    "insert into pets (name, birth_date, type_id, owner_id) values (?, ?, ?, ?)")) {
                insert.setString(1, pet);
                insert.setObject(2, LocalDate.of(2021, 1, 1));
                insert.setInt(3, clinic.typeId("dog"));
                insert.setInt(4, clinic.ownerId(owner));
                insert.executeUpdate();
            }
            CompletableFuture<Boolean> commit = CompletableFuture.supplyAsync(() -> commitOnceAwaited(other));
            browser.submit();
            assertThat(commit.get(30, TimeUnit.SECONDS)).as("the two writes met").isTrue();
        }
    }

    private boolean commitOnceAwaited(Connection other) {
        try {
            boolean awaited = false;
            for (int i = 0; i < 200 && !awaited; i++) {
                Thread.sleep(50);
                awaited = clinic.jdbc.queryForObject(
                        "select exists (select from pg_locks where not granted)", Boolean.class);
            }
            other.commit();
            other.setAutoCommit(true);
            return awaited;
        } catch (SQLException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---- then

    @Then("no data has changed")
    public void nothingChanged() {
        assertThat(clinic.snapshot()).isEqualTo(clinic.before());
    }

    @Then("^exactly (\\d+) owners? (?:was|were) added$")
    public void ownersAdded(int count) {
        if (count > 0) {
            clinic.assertOnlyAdded(Map.of("owners", count));
        } else {
            assertThat(clinic.snapshot().get("owners")).hasSameSizeAs(clinic.before().get("owners"));
        }
    }

    @Then("^nothing has changed except (\\d+ added \\w+(?: and \\d+ added \\w+)*)$")
    public void onlyAdded(String additions) {
        Map<String, Integer> expected = new HashMap<>();
        Matcher matcher = Pattern.compile("(\\d+) added (owner|pet|visit)s?\\b").matcher(additions);
        while (matcher.find()) {
            expected.put(matcher.group(2) + "s", Integer.valueOf(matcher.group(1)));
        }
        assertThat(expected).hasSize(additions.split(" and ").length);
        clinic.assertOnlyAdded(expected);
    }

    @Then("nothing has changed except the owner {string}")
    public void onlyOwnerChanged(String owner) {
        clinic.assertOnlyChanged("owners", clinic.ownerId(owner));
    }

    @Then("nothing has changed except the pet {string} of {string}")
    public void onlyPetChanged(String pet, String owner) {
        clinic.assertOnlyChanged("pets", clinic.petId(pet, owner));
    }

    @Then("the recorded owner {string} {string} is exactly:")
    public void recordedOwner(String firstName, String lastName, DataTable table) {
        List<Map<String, Object>> owners = clinic.jdbc.queryForList(
                "select address, city, telephone from owners where first_name = ? and last_name = ?",
                firstName, lastName);
        assertThat(owners).hasSize(1);
        assertThat(owners.getFirst()).isEqualTo(pairs(table));
    }

    @Then("the new owner has an identifier no other owner has")
    public void newIdentifier() {
        assertThat(clinic.added("owners")).hasSize(1);
        List<Integer> ids = clinic.jdbc.queryForList("select id from owners", Integer.class);
        assertThat(ids).hasSizeGreaterThan(1).doesNotContainNull().doesNotHaveDuplicates();
    }

    @Then("^\"([^\"]*)\" has exactly (\\d+) recorded pets? \"([^\"]*)\"$")
    public void recordedPets(String owner, int count, String pet) {
        assertThat(clinic.jdbc.queryForObject("select count(*) from pets where owner_id = ? and name = ?",
                Integer.class, clinic.ownerId(owner), pet)).isEqualTo(count);
    }

    @Then("^the pet \"([^\"]*)\" of \"([^\"]*)\" has a recorded visit \"([^\"]*)\" on (.+)$")
    public void recordedVisit(String pet, String owner, String description, String date) {
        assertThat(clinic.jdbc.queryForList("select visit_date from visits where pet_id = ? and description = ?",
                LocalDate.class, clinic.petId(pet, owner), description)).containsExactly(date(date));
    }
}
