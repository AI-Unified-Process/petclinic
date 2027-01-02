package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Puts owners, pets, and visits into the database, and checks what the application has stored there. */
public class CustomerSteps {

    private final Database database;
    private final Memory memory;

    public CustomerSteps(Database database, Memory memory) {
        this.database = database;
        this.memory = memory;
    }

    // Owners

    @Given("owner {string} is registered")
    @Given("owner {string} is also registered")
    @Given("owner {string} is registered without a pet")
    @Given("an owner {string} is already registered")
    public void ownerIsRegistered(String owner) {
        database.insertOwner(owner);
    }

    @Given("owner {string} is registered with these contact details:")
    public void ownerIsRegisteredWithContactDetails(String owner, DataTable details) {
        database.insertOwner(owner, details.asMaps().getFirst());
    }

    @Given("another owner {string} from {string} is registered later")
    public void anotherOwnerIsRegisteredLater(String owner, String city) {
        database.insertOwner(owner, Map.of("City", city));
    }

    @Given("the only registered owners are:")
    public void theOnlyRegisteredOwnersAre(DataTable owners) {
        database.deleteCustomers();
        owners.asMaps().forEach(row -> {
            var ownerId = database.insertOwner(row.get("First Name") + " " + row.get("Last Name"), row);
            if (row.get("Pets") != null) {
                List.of(row.get("Pets").split(", ")).forEach(pet -> database.insertPet(ownerId, pet));
            }
        });
    }

    @Given("{string} is the only registered owner")
    public void isTheOnlyRegisteredOwner(String owner) {
        database.deleteCustomers();
        database.insertOwner(owner);
    }

    @Given("no owner is registered")
    public void noOwnerIsRegistered() {
        database.deleteCustomers();
    }

    @Given("no owner and no pet has the number {int}")
    public void noOwnerAndNoPetHasTheNumber(int number) {
        assertThat(database.customerRecords().values()).allSatisfy(records ->
                assertThat((List<?>) records).noneMatch(
                        row -> ((Number) ((Map<?, ?>) row).get("id")).longValue() == number));
    }

    // Pets

    @Given("owner {string} is registered with the pet {string}")
    public void ownerIsRegisteredWithThePet(String owner, String pet) {
        database.insertPet(database.insertOwner(owner), pet);
    }

    @Given("owner {string} is registered with the pets {string}")
    public void ownerIsRegisteredWithThePets(String owner, String pets) {
        var ownerId = database.insertOwner(owner);
        List.of(pets.split(", ")).forEach(pet -> database.insertPet(ownerId, pet));
    }

    @Given("owner {string} is registered with these pets:")
    public void ownerIsRegisteredWithThesePets(String owner, DataTable pets) {
        database.insertOwner(owner);
        ownerHasThesePets(owner, pets);
    }

    @Given("{string} has these pets:")
    public void ownerHasThesePets(String owner, DataTable pets) {
        pets.asMaps().forEach(pet -> database.insertPet(database.ownerId(owner),
                pet.get("Name"), LocalDate.parse(pet.get("Birth Date")), pet.get("Type")));
    }

    @Given("{string} has the pet {string} without a visit")
    public void ownerHasThePetWithoutAVisit(String owner, String pet) {
        database.insertPet(database.ownerId(owner), pet);
    }

    @Given("owner {string} has the pet {string}")
    public void registeredOwnerHasThePet(String owner, String pet) {
        database.insertPet(database.insertOwner(owner), pet);
    }

    @Given("{string} has the pet {string}")
    public void ownerHasThePet(String owner, String pet) {
        database.insertPet(database.ownerId(owner), pet);
    }

    @Given("the clinic treats the pet types {string}")
    @Given("the practice has loaded the pet types {string}")
    public void theClinicTreatsThePetTypes(String types) {
        database.setPetTypes(List.of(types.split(", ")));
    }

    // Visits

    @Given("owner {string} is registered with the pet {string} and a visit of {string}")
    public void ownerIsRegisteredWithThePetAndAVisit(String owner, String pet, String visitor) {
        ownerIsRegisteredWithThePet(owner, pet);
        database.insertVisit(database.petId(visitor), LocalDate.of(2013, 1, 1), "rabies shot");
    }

    @Given("the pets of {string} have these visits:")
    public void thePetsHaveTheseVisits(String owner, DataTable visits) {
        visits.asMaps().forEach(visit -> {
            var petId = database.petId(visit.get("Pet"));
            assertThat(database.ownerIdOfPet(petId)).isEqualTo(database.ownerId(owner));
            database.insertVisit(petId, LocalDate.parse(visit.get("Visit Date")), visit.get("Description"));
        });
    }

    /**
     * The specification uses the same sentence for a visit that exists before the scenario and for the result of a
     * booking. Nothing was saved yet in the first case, so the visit is recorded. In the second case it is checked.
     */
    @Given("{string} has the visit {string} on {string}")
    public void hasTheVisitOn(String pet, String description, String date) {
        if (memory.recordsBeforeSave() == null) {
            laterGetsTheVisit(pet, description, date);
        } else {
            assertThat(database.visits(database.petId(pet)))
                    .contains(List.of(Dates.parse(date).toString(), description));
        }
    }

    @Given("{string} later gets the visit {string} on {string}")
    public void laterGetsTheVisit(String pet, String description, String date) {
        database.insertVisit(database.petId(pet), LocalDate.parse(date), description);
    }

    // What is stored afterwards

    @Then("{string} is registered with exactly these details")
    public void isRegisteredWithExactlyTheseDetails(String owner) {
        assertThat(database.ownerIds(owner)).hasSize(1);
        assertThat(database.owner(database.ownerId(owner))).isEqualTo(memory.entriesBeforeSave());
    }

    @Then("{string} has no pets")
    public void hasNoPets(String owner) {
        assertThat(database.petNames(database.ownerId(owner))).isEmpty();
    }

    @Then("two owners with the name {string} are registered")
    public void twoOwnersWithTheNameAreRegistered(String owner) {
        assertThat(database.ownerIds(owner)).hasSize(2);
    }

    @Then("{string} is registered with the telephone number {string}")
    public void isRegisteredWithTheTelephoneNumber(String owner, String telephone) {
        assertThat(database.owner(database.ownerId(owner))).containsEntry("Telephone", telephone);
    }

    @Then("the telephone number of this owner is {string}")
    public void theTelephoneNumberOfThisOwnerIs(String telephone) {
        assertThat(database.owner(memory.ownerId())).containsEntry("Telephone", telephone);
    }

    @Then("^the (First Name|Last Name|Address|City|Telephone) of this owner is \"(.*)\"$")
    public void theDetailOfThisOwnerIs(String field, String value) {
        assertThat(database.owner(memory.ownerId())).containsEntry(field, value);
    }

    @Then("^all other details of this (owner|pet) are unchanged$")
    public void allOtherDetailsAreUnchanged(String record) {
        var stored = record.equals("owner") ? database.owner(memory.ownerId()) : database.pet(memory.petId());
        assertThat(stored).isEqualTo(memory.detailsWithChange());
    }

    @Then("this owner still has the pet {string}")
    public void thisOwnerStillHasThePet(String pet) {
        assertThat(database.petNames(memory.ownerId())).containsExactly(pet);
    }

    @Then("the city of {string} is unchanged")
    public void theCityIsUnchanged(String owner) {
        assertThat(database.customerRecords()).isEqualTo(memory.recordsBeforeSave());
        assertThat(database.ownerIds(owner)).hasSize(1);
    }

    @Then("^the (Name|Birth Date|Type) of this pet is \"(.*)\"$")
    public void theDetailOfThisPetIs(String field, String value) {
        assertThat(database.pet(memory.petId())).containsEntry(field, value);
    }

    @Then("this pet still belongs to {string}")
    public void thisPetStillBelongsTo(String owner) {
        assertThat(database.ownerIdOfPet(memory.petId())).isEqualTo(database.ownerId(owner));
    }

    @Then("this pet still has the visit {string} on {string}")
    public void thisPetStillHasTheVisit(String description, String date) {
        assertThat(database.visits(memory.petId())).containsExactly(List.of(date, description));
    }

    @Then("{string} has the pet {string} with exactly these details")
    public void hasThePetWithExactlyTheseDetails(String owner, String pet) {
        assertThat(database.petNames(database.ownerId(owner))).contains(pet);
        assertThat(database.pet(database.petId(pet))).isEqualTo(memory.entriesBeforeSave());
    }

    @Then("{string} still has the pet {string}")
    public void stillHasThePet(String owner, String pet) {
        assertThat(database.petNames(database.ownerId(owner))).contains(pet);
    }

    @Then("{string} has the pets {string}")
    public void hasThePets(String owner, String pets) {
        assertThat(database.petNames(database.ownerId(owner))).containsExactlyInAnyOrder(pets.split(", "));
    }

    @Then("{string} has exactly one pet with the name {string}")
    public void hasExactlyOnePetWithTheName(String owner, String pet) {
        assertThat(database.petNames(database.ownerId(owner))).containsOnlyOnce(pet);
    }

    @Then("{string} has the birth date {string}")
    public void hasTheBirthDate(String pet, String date) {
        assertThat(database.pet(database.petId(pet))).containsEntry("Birth Date", Dates.parse(date).toString());
    }

    @Then("{string} has no visits")
    public void hasNoVisits(String pet) {
        assertThat(database.visits(database.petId(pet))).isEmpty();
    }

    @Then("{string} (still )has {int} visit(s)")
    public void hasVisits(String pet, int count) {
        assertThat(database.visits(database.petId(pet))).hasSize(count);
    }

    @Then("{string} has the visit {string} on today's date")
    public void hasTheVisitToday(String pet, String description) {
        assertThat(database.visits(database.petId(pet)))
                .contains(List.of(LocalDate.now().toString(), description));
    }
}
