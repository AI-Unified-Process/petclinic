package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class FindOwnersSteps {

    private final Desk desk;

    public FindOwnersSteps(Desk desk) {
        this.desk = desk;
    }

    private Window window() {
        return desk.window();
    }

    @Given("the clinic user is on the Find Owners screen")
    public void onTheFindOwnersScreen() {
        window().open(Screen.FIND_OWNERS.address());
    }

    @When("the clinic user searches for the last name {string}")
    @Given("the clinic user has searched for the last name {string}")
    public void searchesForTheLastName(String term) {
        onTheFindOwnersScreen();
        window().fill("Last Name", term);
        window().choose("Find Owner");
    }

    @When("the clinic user searches without a search term")
    public void searchesWithoutASearchTerm() {
        onTheFindOwnersScreen();
        window().choose("Find Owner");
    }

    @When("the clinic user chooses {string}")
    public void chooses(String action) {
        window().choose(action);
    }

    @When("the clinic user chooses {string} in the list")
    public void choosesInTheList(String owner) {
        window().openFromList(owner);
    }

    private void theOwnersScreenIsShown() {
        assertThat(window().view()).isInstanceOf(Screen.OWNERS.view());
    }

    @Then("the Owners screen lists exactly {string}")
    public void theOwnersScreenListsExactly(String owners) {
        theOwnersScreenIsShown();
        assertThat(window().column("Name")).containsExactlyInAnyOrder(owners.split(", "));
    }

    @Then("the Owners screen lists {int} owners")
    public void theOwnersScreenLists(int count) {
        theOwnersScreenIsShown();
        assertThat(window().rows()).hasSize(count);
    }

    @Then("the owners are listed in this order:")
    public void theOwnersAreListedInThisOrder(List<String> owners) {
        assertThat(window().column("Name")).isEqualTo(owners);
    }

    @Then("the cities of the listed owners are, in this order:")
    public void theCitiesAre(List<String> cities) {
        assertThat(window().column("City")).isEqualTo(cities);
    }

    @Then("the pets of {string} are listed in this order:")
    public void thePetsAreListedInThisOrder(String owner, List<String> pets) {
        assertThat(window().row(owner).get("Pets").split(", ")).containsExactlyElementsOf(pets);
    }

    @Then("the row of {string} reads:")
    public void theRowReads(String name, DataTable row) {
        assertThat(window().columns()).isEqualTo(row.row(0));
        assertThat(window().row(name)).isEqualTo(row.asMaps().getFirst());
    }

    @Then("the clinic user is told that no owner matches")
    public void isToldThatNoOwnerMatches() {
        assertThat(window().messages()).containsOnlyKeys("Last Name");
        assertThat(window().messages().get("Last Name")).contains("not", "found");
    }

    @Then("the Find Owners screen is still shown")
    public void theFindOwnersScreenIsStillShown() {
        assertThat(window().view()).isInstanceOf(Screen.FIND_OWNERS.view());
    }

    @Then("the search term is still {string}")
    public void theSearchTermIsStill(String term) {
        assertThat(window().entry("Last Name")).isEqualTo(term);
    }

    @Then("the field {string} is empty")
    public void theFieldIsEmpty(String field) {
        assertThat(window().entry(field)).isEmpty();
    }
}
