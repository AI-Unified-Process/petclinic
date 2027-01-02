package ai.unifiedprocess.petclinic.steps;

import static ai.unifiedprocess.petclinic.support.Values.list;
import static ai.unifiedprocess.petclinic.support.Values.pairs;
import static ai.unifiedprocess.petclinic.support.Values.rowsWithoutHeader;
import static org.assertj.core.api.Assertions.assertThat;

import ai.unifiedprocess.petclinic.owner.ui.BookVisitView;
import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.owner.ui.OwnerDetailsView;
import ai.unifiedprocess.petclinic.support.Browser;
import ai.unifiedprocess.petclinic.support.FetchCounter;
import ai.unifiedprocess.petclinic.support.Values;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

/** The Owner Details view and the two long lists. */
public class OwnerSteps {

    private final Browser browser;
    private final FetchCounter fetches;

    public OwnerSteps(Browser browser, FetchCounter fetches) {
        this.browser = browser;
        this.fetches = fetches;
    }

    // --- search ------------------------------------------------------------------------------------------------

    /** The term may itself be quoted, which keeps its surrounding spaces. */
    @When("^the Clinic User searches for \"(.*)\"$")
    public void search(String term) {
        if (!(browser.view() instanceof FindOwnersView)) {
            browser.followNavigation("Find Owners");
        }
        browser.enter("Last name", Values.of(term));
        browser.submit();
    }

    @When("the Clinic User selects {string} in the list")
    public void select(String owner) {
        browser.selectInGrid(owner);
    }

    // --- lists -------------------------------------------------------------------------------------------------

    @Then("^the (?:owners|veterinarians) list shows exactly:$")
    public void listShowsExactly(DataTable table) {
        assertThat(browser.gridHeader()).isEqualTo(Values.rows(table).getFirst());
        assertThat(IntStream.range(0, browser.gridSize()).mapToObj(browser::gridRow).toList())
                .isEqualTo(rowsWithoutHeader(table));
    }

    @Then("the owners {string} are listed")
    public void ownersListed(String names) {
        assertThat(IntStream.range(0, browser.gridSize()).mapToObj(row -> browser.gridRow(row).getFirst()).toList())
                .isEqualTo(list(names));
    }

    @Then("^row (\\d+) of the list shows (\".*\")$")
    public void rowShows(int row, String cells) {
        // the cells are quoted, and a cell may contain a comma
        assertThat(browser.gridRow(row - 1))
                .isEqualTo(List.of(cells.substring(1, cells.length() - 1).split("\", \"")));
    }

    @Then("no list is shown")
    public void noList() {
        assertThat(browser.showsList()).isFalse();
    }

    @Then("the list loads its rows from the backend while the user scrolls")
    public void lazy() {
        int size = browser.gridSize();
        assertThat(rowsReadFor(size - 2, 2)).as("rows read for the end of the list").isEqualTo(2);
        assertThat(rowsReadFor(0, 2)).as("rows read after scrolling back").isEqualTo(2);
    }

    @Then("one scroll step of {int} rows fetches {int} rows")
    public void scrollStep(int step, int expected) {
        for (int first = 0; first + step <= browser.gridSize(); first += step) {
            assertThat(rowsReadFor(first, step)).as("rows read for the rows from " + first).isEqualTo(expected);
        }
    }

    /** The rows the database delivers when rows come into sight that the browser does not hold yet. */
    private int rowsReadFor(int firstRow, int rows) {
        browser.scrollTo(browser.gridSize(), 0);
        fetches.reset();
        browser.scrollTo(firstRow, rows);
        return fetches.rows();
    }

    @Then("scrolling to the end shows {int} rows")
    public void scrollToEnd(int expected) {
        var communicator = browser.grid().getDataCommunicator();
        assertThat(browser.gridSize()).isEqualTo(expected);
        var seen = new HashSet<Object>();
        for (int first = 0; first < expected; first += 50) {
            int rows = Math.min(50, expected - first);
            browser.scrollTo(first, rows);
            IntStream.range(first, first + rows).forEach(row -> seen.add(communicator.getItem(row)));
        }
        assertThat(seen).doesNotContainNull().hasSize(expected);
    }

    // --- owner details -----------------------------------------------------------------------------------------

    @Then("the Owner Details view shows:")
    public void ownerDetails(DataTable table) {
        assertOwnerDetails();
        pairs(table).forEach((label, value) ->
                assertThat(browser.facts().get(Character.toUpperCase(label.charAt(0)) + label.substring(1)))
                        .as(label).isEqualTo(value));
    }

    @Then("the pets listed are exactly:")
    public void pets(DataTable table) {
        assertOwnerDetails();
        assertThat(browser.petPanels().stream().map(browser::petFacts)
                .map(pet -> List.of(pet.get("Name"), pet.get("Birth Date"), pet.get("Type"))).toList())
                .isEqualTo(rowsWithoutHeader(table));
    }

    @Then("the pet {string} is shown with {string} in place of its visits")
    public void petWithoutVisits(String pet, String text) {
        assertOwnerDetails();
        var panel = browser.petPanel(pet);
        assertThat(Browser.visits(panel)).isEmpty();
        assertThat(Browser.text(panel)).contains(text);
    }

    @Then("the visits listed for the pet {string} are exactly:")
    public void visits(String pet, DataTable table) {
        assertOwnerDetails();
        assertThat(Browser.visits(browser.petPanel(pet))).isEqualTo(rowsWithoutHeader(table));
    }

    @Then("the recorded visits shown with the form are exactly:")
    public void visitsWithForm(DataTable table) {
        assertThat(browser.view()).isInstanceOf(BookVisitView.class);
        assertThat(Browser.visits(browser.view())).isEqualTo(rowsWithoutHeader(table));
    }

    @Then("the actions {string}, {string} are offered")
    public void actions(String first, String second) {
        assertOwnerDetails();
        assertThat(browser.actions()).contains(first, second);
    }

    @Then("for each pet the actions {string}, {string} are offered")
    public void petActions(String first, String second) {
        assertOwnerDetails();
        assertThat(browser.petPanels()).isNotEmpty()
                .allSatisfy(panel -> assertThat(browser.actions(panel)).contains(first, second));
    }

    private void assertOwnerDetails() {
        assertThat(browser.view()).isInstanceOf(OwnerDetailsView.class);
    }
}
