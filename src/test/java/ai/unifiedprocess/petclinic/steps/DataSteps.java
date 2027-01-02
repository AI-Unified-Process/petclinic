package ai.unifiedprocess.petclinic.steps;

import static ai.unifiedprocess.petclinic.support.Values.list;
import static ai.unifiedprocess.petclinic.support.Values.pairs;
import static ai.unifiedprocess.petclinic.support.Values.rowsWithoutHeader;
import static org.assertj.core.api.Assertions.assertThat;

import ai.unifiedprocess.petclinic.support.Browser;
import ai.unifiedprocess.petclinic.support.ClinicData;
import ai.unifiedprocess.petclinic.support.Values;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.util.Map;
import java.util.regex.Pattern;

/** What is on record before a scenario, and what is on record after it. */
public class DataSteps {

    private static final Pattern ADDED = Pattern.compile("(\\d+) added (owner|pet|visit)");

    private final ClinicData data;
    private final Browser browser;

    public DataSteps(ClinicData data, Browser browser) {
        this.data = data;
        this.browser = browser;
    }

    // --- owners ------------------------------------------------------------------------------------------------

    @Given("the clinic's reference data is on record")
    public void referenceData() {
        data.reset();
    }

    @Given("the owner {string}, {string}, {string}, {string} is on record")
    public void owner(String name, String address, String city, String telephone) {
        data.putOwner(name, address, city, telephone);
    }

    @Given("exactly these owners are on record:")
    public void exactlyTheseOwners(DataTable table) {
        data.removeOwnersExcept("");
        for (var row : table.asMaps()) {
            var name = row.get("first name") + " " + row.get("last name");
            data.putOwner(name, row.get("address"), row.get("city"), row.get("telephone"));
            list(row.get("pets")).forEach(pet -> data.addPet(name, pet, "2020-01-01", "cat"));
        }
    }

    @Given("{string} is the only owner on record")
    public void onlyOwner(String name) {
        data.removeOwnersExcept(name);
        assertThat(data.ownersStartingWith("")).containsExactly(name);
    }

    @Given("no owner is on record")
    public void noOwner() {
        data.removeOwnersExcept("");
    }

    @Given("{string} is the only owner whose last name starts with {string}")
    public void onlyOwnerStartingWith(String name, String lastName) {
        assertThat(data.ownersStartingWith(lastName)).containsExactly(name);
    }

    @Given("no owner's last name starts with {string}")
    public void noOwnerStartingWith(String lastName) {
        assertThat(data.ownersStartingWith(lastName)).isEmpty();
    }

    // --- pets and visits ---------------------------------------------------------------------------------------

    @Given("the pet types {string} are configured")
    public void petTypes(String names) {
        data.setPetTypes(list(names));
    }

    @Given("{string} owns exactly these pets:")
    public void exactlyThesePets(String owner, DataTable table) {
        data.removePets(owner);
        rowsWithoutHeader(table).forEach(pet -> data.addPet(owner, pet.get(0), pet.get(1), pet.get(2)));
    }

    @Given("^\"([^\"]*)\" also owns the pet \"([^\"]*)\", an? (\\w+) born on (\\S+)$")
    public void additionalPet(String owner, String pet, String type, String birthDate) {
        data.addPet(owner, pet, birthDate, type);
    }

    @Given("the pet {string} of {string} has exactly these visits:")
    public void exactlyTheseVisits(String pet, String owner, DataTable table) {
        data.removeVisits(owner, pet);
        visitsInThisOrder(pet, owner, table);
    }

    @Given("these visits are booked for the pet {string} of {string} in this order:")
    public void visitsInThisOrder(String pet, String owner, DataTable table) {
        rowsWithoutHeader(table).forEach(visit -> data.addVisit(owner, pet, visit.get(0), visit.get(1)));
    }

    // --- veterinarians -----------------------------------------------------------------------------------------

    @Given("these veterinarians are on record:")
    public void theseVets(DataTable table) {
        data.removeVets();
        rowsWithoutHeader(table).forEach(vet -> data.addVet(vet.get(0), vet.get(1), list(vet.get(2))));
    }

    @Given("no veterinarian is on record")
    public void noVet() {
        data.removeVets();
    }

    @Given("the veterinarian {string} {string} with the specialties {string} is on record")
    public void vet(String firstName, String lastName, String specialties) {
        data.addVet(firstName, lastName, list(specialties));
    }

    @Given("{int} more veterinarians are on record")
    public void moreVets(int count) {
        for (int i = 1; i <= count; i++) {
            data.addVet("First" + i, "Last" + i, list("surgery"));
        }
    }

    // --- failures and other users ------------------------------------------------------------------------------

    @Given("^the (owners|veterinarians) cannot be read from the database$")
    public void unreadable(String what) {
        data.makeUnreadable(what.equals("owners") ? "owners" : "vets");
    }

    @Given("another Clinic User changes {string} to {string}, {string}, {string}, {string}")
    public void anotherUserChangesOwner(String owner, String name, String address, String city, String telephone) {
        try (var other = browser.ofAnotherUser()) {
            other.open("owners/" + data.ownerId(owner) + "/edit");
            other.enter("First Name", name.split(" ", 2)[0]);
            other.enter("Last Name", name.split(" ", 2)[1]);
            other.enter("Address", address);
            other.enter("City", city);
            other.enter("Telephone", telephone);
            other.submit();
            assertThat(other.notifications()).contains("Owner Values Updated");
        }
    }

    @Given("^another Clinic User changes the pet \"([^\"]*)\" of \"([^\"]*)\" to \"([^\"]*)\", an? (\\w+) born on (\\S+)$")
    public void anotherUserChangesPet(String pet, String owner, String name, String type, String birthDate) {
        try (var other = browser.ofAnotherUser()) {
            other.open("owners/" + data.ownerId(owner) + "/pets/" + data.petId(owner, pet) + "/edit");
            other.enter("Name", name);
            other.enter("Birth Date", birthDate);
            other.enter("Type", type);
            other.submit();
            assertThat(other.notifications()).contains("Pet details has been edited");
        }
    }

    // --- outcome -----------------------------------------------------------------------------------------------

    @Then("no data has changed")
    public void nothingChanged() {
        assertChanges(Map.of(), null);
    }

    @Then("^exactly (\\d+) owners? (?:was|were) added$")
    public void ownersAdded(long count) {
        assertThat(data.changes().added("owners")).isEqualTo(count);
    }

    @Then("^nothing has changed except (\\d+ added .+)$")
    public void onlyAdded(String parts) {
        var expected = new java.util.HashMap<String, Long>();
        for (var part : parts.split(" and ")) {
            var added = ADDED.matcher(part);
            assertThat(added.matches()).as(part).isTrue();
            expected.put(added.group(2) + "s", Long.valueOf(added.group(1)));
        }
        assertChanges(expected, null);
    }

    @Then("nothing has changed except the owner {string}")
    public void onlyOwnerChanged(String owner) {
        assertChanges(Map.of(), "owners " + data.ownerId(owner));
    }

    @Then("nothing has changed except the pet {string} of {string}")
    public void onlyPetChanged(String pet, String owner) {
        assertChanges(Map.of(), "pets " + data.petId(owner, pet));
    }

    private void assertChanges(Map<String, Long> added, String changedRow) {
        var changes = data.changes();
        assertThat(changes.added()).hasSize(Math.toIntExact(added.values().stream().mapToLong(n -> n).sum()));
        added.forEach((table, count) -> assertThat(changes.added(table)).as(table).isEqualTo(count));
        assertThat(changes.removed()).isEmpty();
        if (changedRow == null) {
            assertThat(changes.changed()).isEmpty();
        } else {
            assertThat(changes.changed()).containsOnlyKeys(changedRow);
        }
    }

    @Then("the new owner has an identifier no other owner has")
    public void newIdentifier() {
        // the changes are keyed by identifier, and the identifier is one that was not there before
        var changes = data.changes();
        assertThat(changes.added("owners")).isEqualTo(1);
        assertThat(changes.changed()).isEmpty();
        int id = Integer.parseInt(changes.added().keySet().iterator().next().split(" ")[1]);
        assertThat(data.jdbc().queryForObject("SELECT count(*) FROM owners WHERE id = ?", Integer.class, id))
                .isEqualTo(1);
    }

    @Then("the recorded owner {string} {string} is exactly:")
    public void recordedOwner(String firstName, String lastName, DataTable table) {
        var row = data.jdbc().queryForMap(
                "SELECT address, city, telephone FROM owners WHERE first_name = ? AND last_name = ?",
                firstName, lastName);
        assertThat(row).isEqualTo(pairs(table));
    }

    @Then("{string} has exactly {int} recorded pet {string}")
    public void recordedPets(String owner, int count, String pet) {
        assertThat(data.countPets(owner, pet)).isEqualTo(count);
    }

    @Then("^the pet \"([^\"]*)\" of \"([^\"]*)\" has a recorded visit \"([^\"]*)\" on (.+)$")
    public void recordedVisit(String pet, String owner, String description, String date) {
        assertThat(data.jdbc().queryForList("SELECT visit_date::text FROM visits WHERE pet_id = ? AND description = ?",
                String.class, data.petId(owner, pet), description)).containsExactly(Values.of(date));
    }
}
