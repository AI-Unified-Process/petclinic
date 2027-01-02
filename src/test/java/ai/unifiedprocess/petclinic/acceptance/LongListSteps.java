package ai.unifiedprocess.petclinic.acceptance;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.BoundingBox;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

/** Scrolls through long lists in a real browser and counts the rows that the application fetches for it. */
public class LongListSteps {

    private static final int SCROLL_STEP_IN_PIXELS = 3000;

    private final Database database;
    private final RealBrowser browser;
    private final LoadedRows loadedRows;

    private int rowsOfShortList;

    public LongListSteps(Database database, RealBrowser browser, LoadedRows loadedRows) {
        this.database = database;
        this.browser = browser;
        this.loadedRows = loadedRows;
    }

    private void prepare(String list, int rows) {
        if (list.equals("owner list")) {
            database.deleteCustomers();
            database.insertOwners(rows);
        } else {
            database.deleteVets();
            database.insertVets(rows);
        }
    }

    private void open(String list) {
        loadedRows.reset();
        browser.open((list.equals("owner list") ? Screen.OWNERS : Screen.VETERINARIANS).address());
        assertThat(row(1)).isVisible();
        waitUntilNothingMoreIsLoaded();
    }

    /** The cell with the name of the row with this number in the test data. */
    private Locator row(int number) {
        return browser.page().locator("vaadin-grid-cell-content")
                .filter(new Locator.FilterOptions().setHasText("%06d".formatted(number)));
    }

    private int waitUntilNothingMoreIsLoaded() {
        int before;
        do {
            before = loadedRows.count();
            browser.page().waitForTimeout(400);
        } while (loadedRows.count() != before);
        return before;
    }

    /** Turns the mouse wheel over the list and returns how many rows were loaded for it. */
    private int scrollOneStep() {
        BoundingBox grid = browser.page().locator("vaadin-grid").boundingBox();
        browser.page().mouse().move(grid.x + grid.width / 2, grid.y + grid.height / 2);
        var before = loadedRows.count();
        browser.page().mouse().wheel(0, SCROLL_STEP_IN_PIXELS);
        return waitUntilNothingMoreIsLoaded() - before;
    }

    @Given("{int} owners are registered")
    public void ownersAreRegistered(int count) {
        prepare("owner list", count);
    }

    @Given("the clinic has {int} veterinarians")
    public void theClinicHasVeterinarians(int count) {
        prepare("vet directory", count);
    }

    @Given("^the (owner list|vet directory) contains (\\d+) rows$")
    public void theListContainsRows(String list, int rows) {
        prepare(list, rows);
    }

    @When("the clinic user browses all owners")
    public void browsesAllOwners() {
        open("owner list");
    }

    @When("^a visitor opens the owner list$")
    public void opensTheOwnerList() {
        open("owner list");
    }

    /** The step "a visitor opens the vet directory" opens it without a browser, so this opens it once more in one. */
    private void openInBrowserIfNecessary() {
        if (!browser.isUsed()) {
            open("vet directory");
        }
    }

    @Then("^only a part of the (\\d+) (?:owners|veterinarians) has been loaded$")
    public void onlyAPartHasBeenLoaded(int total) {
        openInBrowserIfNecessary();
        assertThat(loadedRows.count()).isPositive().isLessThan(total);
    }

    @Then("^scrolling down loads further (?:owners|veterinarians)$")
    public void scrollingDownLoadsFurtherRows() {
        assertThat(scrollOneStep()).isPositive();
    }

    @Then("^scrolling to the end shows the last of the (\\d+) (?:owners|veterinarians)$")
    public void scrollingToTheEndShowsTheLastRow(int total) {
        assertThat(row(total)).hasCount(0);
        browser.page().locator("vaadin-grid table")
                .evaluate("table => table.scrollTop = table.scrollHeight");
        assertThat(row(total)).isVisible();
    }

    @Then("there is no page number, no page size, and no control to go to another page")
    public void thereAreNoPageControls() {
        openInBrowserIfNecessary();
        var screen = browser.page().locator("vaadin-app-layout > vaadin-vertical-layout");
        assertThat(screen).hasCount(1);
        assertThat(screen.locator("vaadin-grid")).isVisible();
        assertThat(screen.locator("button, vaadin-button, input, select, vaadin-select, vaadin-combo-box"))
                .hasCount(0);
        assertThat(screen.locator("a:not([href^='owners/'])")).hasCount(0);
        assertThat(screen).not().containsText(java.util.regex.Pattern.compile("\\bpage\\b", java.util.regex.Pattern.CASE_INSENSITIVE));
    }

    @Given("^the number of rows loaded by one scroll step in a (owner list|vet directory) of (\\d+) rows is known$")
    public void theNumberOfRowsLoadedByOneScrollStepIsKnown(String list, int rows) {
        prepare(list, rows);
        open(list);
        rowsOfShortList = scrollOneStep();
        assertThat(rowsOfShortList).isPositive();
    }

    private int rowsOfLongList;

    @When("^a visitor scrolls one step in a (owner list|vet directory) of (\\d+) rows$")
    public void scrollsOneStep(String list, int rows) {
        prepare(list, rows);
        open(list);
        rowsOfLongList = scrollOneStep();
    }

    @Then("^not more rows are loaded than in the list of \\d+ rows$")
    public void notMoreRowsAreLoaded() {
        assertThat(rowsOfLongList).isPositive().isLessThanOrEqualTo(rowsOfShortList);
    }
}
