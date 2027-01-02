package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** The owner's record, and the history on the Book Visit screen. */
public class OwnerRecordSteps {

    private final Database database;
    private final Desk desk;

    public OwnerRecordSteps(Database database, Desk desk) {
        this.database = database;
        this.desk = desk;
    }

    private Window window() {
        return desk.window();
    }

    @Given("the clinic user is on the record of {string}")
    @When("the clinic user opens the record of {string}")
    public void opensTheRecord(String owner) {
        window().open(Screen.OWNER_RECORD.address(database.ownerId(owner)));
    }

    @Then("the record of {string} is shown")
    public void theRecordIsShown(String owner) {
        assertThat(window().view()).isInstanceOf(Screen.OWNER_RECORD.view());
        assertThat(window().details()).containsEntry("Name", owner);
        assertThat(database.ownerIds(owner)).map(Screen.OWNER_RECORD::address).contains(window().address());
    }

    @Then("the record shows:")
    public void theRecordShows(DataTable details) {
        assertThat(window().details()).isEqualTo(details.asMaps().getFirst());
    }

    @Then("the record shows the contact details of {string}")
    public void theRecordShowsTheContactDetails(String owner) {
        var stored = database.owner(database.ownerId(owner));
        assertThat(window().details()).isEqualTo(Map.of(
                "Name", owner,
                "Address", stored.get("Address"),
                "City", stored.get("City"),
                "Telephone", stored.get("Telephone")));
    }

    @Then("the record shows the city {string}")
    public void theRecordShowsTheCity(String city) {
        assertThat(window().details()).containsEntry("City", city);
    }

    // Pets

    private List<Map<String, String>> shownPets() {
        return window().petCards().stream().map(Window::details).toList();
    }

    @Then("the record shows the pets:")
    public void theRecordShowsThePets(DataTable pets) {
        assertThat(shownPets()).containsExactlyInAnyOrderElementsOf(pets.asMaps());
    }

    @Then("the pets are listed in this order:")
    public void thePetsAreListedInThisOrder(List<String> names) {
        assertThat(shownPets()).extracting(pet -> pet.get("Name")).isEqualTo(names);
    }

    @Then("the record shows the pet {string}")
    public void theRecordShowsThePet(String pet) {
        assertThat(shownPets()).extracting(shown -> shown.get("Name")).contains(pet);
    }

    @Then("the record shows no pets")
    public void theRecordShowsNoPets() {
        assertThat(window().petCards()).isEmpty();
    }

    @Then("the birth date of {string} is shown as {string}")
    public void theBirthDateIsShownAs(String pet, String date) {
        assertThat(Window.details(window().petCard(pet))).containsEntry("Birth Date", date);
    }

    // Visits

    private List<List<String>> shownVisits(String pet) {
        return Window.visits(window().petCard(pet));
    }

    @Then("the record shows for the pet {string} the visits:")
    public void theRecordShowsTheVisits(String pet, DataTable visits) {
        assertThat(shownVisits(pet)).containsExactlyInAnyOrderElementsOf(visits.asLists().stream().skip(1).toList());
    }

    @Then("the record shows for {string} the visit {string} on {string}")
    public void theRecordShowsTheVisit(String pet, String description, String date) {
        assertThat(shownVisits(pet)).contains(List.of(date, description));
    }

    @Then("the visits of {string} are listed in this order:")
    public void theVisitsAreListedInThisOrder(String pet, DataTable visits) {
        assertThat(shownVisits(pet)).isEqualTo(visits.asLists());
    }

    @Then("the last two visits of {string} are, in this order:")
    public void theLastTwoVisitsAre(String pet, DataTable visits) {
        var shown = shownVisits(pet);
        assertThat(shown.subList(shown.size() - 2, shown.size())).isEqualTo(visits.asLists());
    }

    @Then("the record shows the pet {string} with no visits")
    public void theRecordShowsThePetWithNoVisits(String pet) {
        assertThat(shownVisits(pet)).isEmpty();
    }

    @Then("the earlier visits are listed in this order:")
    public void theEarlierVisitsAre(DataTable visits) {
        assertThat(Window.visits(window().view())).isEqualTo(visits.asLists());
    }

    @Then("the earlier visits do not contain {string}")
    public void theEarlierVisitsDoNotContain(String description) {
        assertThat(Window.visits(window().view())).isNotEmpty()
                .noneMatch(visit -> visit.contains(description));
    }

    @Then("no earlier visits are shown")
    public void noEarlierVisitsAreShown() {
        assertThat(window().view()).isInstanceOf(Screen.BOOK_VISIT.view());
        assertThat(Window.visits(window().view())).isEmpty();
    }

    @Then("the pet is shown for reading only as:")
    public void thePetIsShownForReadingOnly(DataTable details) {
        var pet = details.asMaps().getFirst();
        assertThat(window().details()).isEqualTo(pet);
        assertThat(window().fields()).doesNotContainAnyElementsOf(pet.keySet());
    }

    // Labels

    @Then("the owner is described with the labels {string}")
    public void theOwnerIsDescribedWithTheLabels(String labels) {
        assertThat(window().details().keySet()).containsExactly(labels.split(", "));
    }

    @Then("each pet is described with the labels {string}")
    public void eachPetIsDescribedWithTheLabels(String labels) {
        assertThat(shownPets()).isNotEmpty()
                .allSatisfy(pet -> assertThat(pet.keySet()).containsExactly(labels.split(", ")));
    }

    @Then("each visit is described with the labels {string}")
    public void eachVisitIsDescribedWithTheLabels(String labels) {
        assertThat(window().petCards()).isNotEmpty()
                .allSatisfy(card -> assertThat(Window.visitLabels(card)).containsExactly(labels.split(", ")));
    }

    // Actions

    @When("the clinic user chooses to correct the owner")
    public void choosesToCorrectTheOwner() {
        window().choose("Edit Owner");
    }

    @When("the clinic user chooses to add a pet")
    public void choosesToAddAPet() {
        window().choose("Add New Pet");
    }

    @When("the clinic user chooses to correct the details for the pet {string}")
    public void choosesToCorrectThePet(String pet) {
        window().choose("Edit Pet", window().petCard(pet));
    }

    @When("the clinic user chooses to book a visit for the pet {string}")
    public void choosesToBookAVisit(String pet) {
        window().choose("Add Visit", window().petCard(pet));
    }

    @Then("^the (Edit Owner|Add Pet) screen for \"(.*)\" is shown$")
    public void theScreenForTheOwnerIsShown(String screen, String owner) {
        assertThat(window().view()).isInstanceOf(Screen.named(screen).view());
        assertThat(window().address()).isEqualTo(Screen.named(screen).address(database.ownerId(owner)));
    }

    @Then("^the (Edit Pet|Book Visit) screen for the pet \"(.*)\" of \"(.*)\" is shown$")
    public void theScreenForThePetIsShown(String screen, String pet, String owner) {
        assertThat(window().view()).isInstanceOf(Screen.named(screen).view());
        assertThat(window().address())
                .isEqualTo(Screen.named(screen).address(database.ownerId(owner), database.petId(pet)));
    }

    @Then("the actions {string} and {string} are offered for each pet")
    public void theActionsAreOfferedForEachPet(String first, String second) {
        assertThat(window().petCards()).isNotEmpty()
                .allSatisfy(card -> assertThat(Window.actions(card)).containsExactly(first, second));
    }

    /** The specification names every action of the record. Nothing else may be there. */
    @Then("^there is no action to (?:remove the owner, the pet, or the visit|change the visit)$")
    public void thereIsNoOtherAction() {
        assertThat(window().petCards()).isNotEmpty().allSatisfy(card -> assertThat(Window.visits(card)).isNotEmpty());
        assertThat(window().actions())
                .containsExactlyInAnyOrder("Edit Owner", "Add New Pet", "Edit Pet", "Add Visit");
        assertThat(window().fields()).isEmpty();
    }
}
