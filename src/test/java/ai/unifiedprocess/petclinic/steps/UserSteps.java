package ai.unifiedprocess.petclinic.steps;

import ai.unifiedprocess.petclinic.owner.ui.EditOwnerView;
import ai.unifiedprocess.petclinic.owner.ui.EditPetView;
import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.owner.ui.NewOwnerView;
import ai.unifiedprocess.petclinic.owner.ui.NewPetView;
import ai.unifiedprocess.petclinic.owner.ui.NewVisitView;
import ai.unifiedprocess.petclinic.owner.ui.OwnerDetailsView;
import ai.unifiedprocess.petclinic.shell.ErrorView;
import ai.unifiedprocess.petclinic.shell.PageNotFoundView;
import ai.unifiedprocess.petclinic.shell.WelcomeView;
import ai.unifiedprocess.petclinic.vet.ui.VeterinariansView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.DescriptionList;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.data.provider.DataCommunicator;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinRequest;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static ai.unifiedprocess.petclinic.steps.Values.names;
import static ai.unifiedprocess.petclinic.steps.Values.pairs;
import static ai.unifiedprocess.petclinic.steps.Values.rows;
import static ai.unifiedprocess.petclinic.steps.Values.value;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What the visitor and the clinic user do and see. */
public class UserSteps {

    private static final String USER = "^the (?:Clinic User|Visitor) ";

    private static final Map<String, Class<? extends Component>> VIEWS = Map.of(
            "UC-001", WelcomeView.class,
            "UC-002", VeterinariansView.class,
            "UC-003", NewOwnerView.class,
            "UC-004", FindOwnersView.class,
            "UC-005", OwnerDetailsView.class,
            "UC-006", EditOwnerView.class,
            "UC-007", NewPetView.class,
            "UC-008", EditPetView.class,
            "UC-009", NewVisitView.class);

    private final Browser browser;
    private final ClinicDatabase clinic;
    private final QueryLog queries;

    public UserSteps(Browser browser, ClinicDatabase clinic, QueryLog queries) {
        this.browser = browser;
        this.clinic = clinic;
        this.queries = queries;
    }

    // ---- navigation

    @Given("nobody is logged in")
    public void nobodyIsLoggedIn() {
        assertThat(VaadinRequest.getCurrent().getUserPrincipal()).isNull();
    }

    @When(USER + "opens the address \"([^\"]*)\"$")
    public void open(String address) {
        browser.open(address);
    }

    @Given(USER + "is on the welcome page$")
    public void onWelcomePage() {
        browser.open("/");
        viewIsShown("UC-001");
    }

    @Given(USER + "is on the Find Owners view$")
    public void onFindOwners() {
        browser.open("/");
        navigate("Find Owners");
        findOwnersIsShown();
    }

    @When(USER + "opens the veterinarians list$")
    public void openVeterinarians() {
        browser.open("/");
        navigate("Veterinarians");
    }

    @When(USER + "follows the navigation link \"([^\"]*)\"$")
    public void navigate(String label) {
        browser.test(browser.find(SideNav.class).single()).clickItem(label);
        browser.respond();
    }

    @When(USER + "follows the link \"([^\"]*)\"$")
    public void followLink(String text) {
        browser.test(browser.find(RouterLink.class, browser.view()).withText(text).single()).click();
        browser.respond();
    }

    /** Opening the details as such; whether they are shown is checked by the steps that follow. */
    @When(USER + "opens the details of \"([^\"]*)\"$")
    public void openDetails(String owner) {
        browser.open("owners/" + clinic.ownerId(owner));
    }

    @Given(USER + "is on the details of \"([^\"]*)\"$")
    public void onDetails(String owner) {
        openDetails(owner);
        assertThat(detailsShown()).containsEntry("name", owner);
    }

    @When(USER + "opens the details of an owner that does not exist$")
    public void openUnknownDetails() {
        browser.open("owners/" + clinic.unknownId("owners"));
    }

    @When(USER + "opens the edit form of an owner that does not exist$")
    public void openUnknownOwnerForm() {
        browser.open("owners/" + clinic.unknownId("owners") + "/edit");
    }

    @When(USER + "opens the pet form of an owner that does not exist$")
    public void openPetFormOfUnknownOwner() {
        browser.open("owners/" + clinic.unknownId("owners") + "/pets/new");
    }

    @When(USER + "opens the (edit|visit) form of the pet \"([^\"]*)\" under an owner that does not exist$")
    public void openPetUnderUnknownOwner(String form, String pet) {
        openPetForm(form, clinic.unknownId("owners"), petIdByName(pet));
    }

    @When(USER + "opens the (edit|visit) form of a pet that does not exist under \"([^\"]*)\"$")
    public void openUnknownPet(String form, String owner) {
        openPetForm(form, clinic.ownerId(owner), clinic.unknownId("pets"));
    }

    @When(USER + "opens the (edit|visit) form of the pet \"([^\"]*)\" under the owner \"([^\"]*)\"$")
    public void openPetUnderOwner(String form, String pet, String owner) {
        openPetForm(form, clinic.ownerId(owner), petIdByName(pet));
    }

    private int petIdByName(String pet) {
        return clinic.jdbc.queryForObject("select id from pets where name = ?", Integer.class, pet);
    }

    private void openPetForm(String form, int ownerId, int petId) {
        browser.open("owners/%d/pets/%d/%s".formatted(ownerId, petId, form.equals("edit") ? "edit" : "visits/new"));
    }

    @When(USER + "chooses \"([^\"]*)\"$")
    public void choose(String action) {
        browser.click(browser.button(action));
    }

    @When(USER + "chooses \"([^\"]*)\" next to the pet \"([^\"]*)\"$")
    public void chooseForPet(String action, String pet) {
        browser.click(browser.button(action, petPanel(pet)));
    }

    // ---- forms

    /** The search is at hand on the Find Owners view; from anywhere else the navigation leads there. */
    @When(USER + "searches for \"(.*)\"$")
    public void search(String term) {
        if (!(browser.view() instanceof FindOwnersView)) {
            navigate("Find Owners");
        }
        browser.enter("Last name", value(term));
        queries.clear();
        browser.submit();
    }

    @When(USER + "enters:$")
    public void enter(DataTable table) {
        pairs(table).forEach(browser::enter);
    }

    @When(USER + "enters a valid owner$")
    public void enterValidOwner() {
        Map.of("First Name", "Jane", "Last Name", "Whitfield", "Address", "123 Oak St", "City", "Madison",
                "Telephone", "5551234567").forEach(browser::enter);
    }

    @When(USER + "enters (\\d+) \\+ (\\d+) characters into \"([^\"]*)\"$")
    public void enterCharacters(int max, int more, String field) {
        browser.enter(field, "x".repeat(max + more));
    }

    @When(USER + "enters (\\d+) characters surrounded by spaces into \"([^\"]*)\"$")
    public void enterCharactersWithSpaces(int count, String field) {
        browser.enter(field, "  " + "x".repeat(count) + "  ");
    }

    @When(USER + "submits the form$")
    public void submit() {
        queries.clear();
        browser.submit();
    }

    @When(USER + "cancels$")
    public void cancel() {
        browser.cancel();
    }

    @Then("the form shows:")
    public void formShows(DataTable table) {
        pairs(table).forEach((label, expected) ->
                assertThat(browser.fieldValue(label)).as(label).isEqualTo(expected));
    }

    @Then("^the form has exactly the fields (.+)$")
    public void formHasFields(String labels) {
        assertThat(browser.fields()).extracting(Browser::label).containsExactlyElementsOf(quoted(labels));
    }

    @Then("^the form names the (owner|pet) \"([^\"]*)\"$")
    public void formNames(String kind, String name) {
        assertThat(browser.find(DescriptionList.Description.class, browser.view()).withClassName(kind).single()
                .getText()).isEqualTo(name);
    }

    @Then("the field {string} is rejected")
    public void fieldIsRejected(String field) {
        assertThat(browser.rejectedFields()).contains(field);
        assertThat(browser.validated(field).getErrorMessage()).as("error of %s", field).isNotBlank();
    }

    @Then("only the field {string} is rejected")
    public void onlyFieldIsRejected(String field) {
        assertThat(browser.rejectedFields()).containsExactly(field);
        fieldIsRejected(field);
    }

    @Then("the field {string} shows the error {string}")
    public void fieldShowsError(String field, String message) {
        assertThat(browser.validated(field).isInvalid()).isTrue();
        assertThat(browser.validated(field).getErrorMessage()).isEqualTo(message);
    }

    @Then("the field {string} shows no error")
    public void fieldShowsNoError(String field) {
        assertThat(browser.view()).isInstanceOf(FindOwnersView.class);
        assertThat(browser.validated(field).isInvalid()).isFalse();
    }

    @Then("the error of the field {string} states the maximum length {int}")
    public void errorStatesLength(String field, int max) {
        assertThat(browser.validated(field).getErrorMessage()).containsPattern("\\b" + max + "\\b");
    }

    @Then("the field {string} still holds {int} characters")
    public void fieldHolds(String field, int count) {
        assertThat(browser.fieldValue(field)).hasSize(count);
    }

    @Then("the field {string} offers exactly {string} in this order")
    public void fieldOffers(String field, String options) {
        assertThat(browser.offers(field)).containsExactlyElementsOf(names(options));
    }

    @Then("the field {string} accepts no value outside the configured pet types")
    public void fieldAcceptsOnlyTypes(String field) {
        assertThat(browser.offers(field)).containsExactlyInAnyOrderElementsOf(
                clinic.jdbc.queryForList("select name from types", String.class));
        String before = browser.fieldValue(field);
        assertThatThrownBy(() -> browser.enter(field, "dragon")).isInstanceOf(RuntimeException.class);
        assertThat(browser.fieldValue(field)).isEqualTo(before);
    }

    @Then("the field {string} cannot be cleared")
    public void fieldCannotBeCleared(String field) {
        Select<?> select = browser.select(field);
        assertThat(select.getValue()).isNotNull();
        assertThat(select.isEmptySelectionAllowed()).as("empty choice offered").isFalse();
        assertThat(browser.offers(field)).doesNotContain("");
    }

    @Then("the notification {string} is shown")
    public void notificationIsShown(String message) {
        assertThat(browser.notifications()).containsExactly(message);
    }

    // ---- views

    @Then("the welcome page is shown with the clinic logo and a decorative image")
    public void welcomePage() {
        viewIsShown("UC-001");
        List<Image> images = browser.all(Image.class);
        assertThat(images).hasSize(2);
        assertThat(images).allSatisfy(image ->
                assertThat(getClass().getResource("/META-INF/resources/" + image.getSrc())).isNotNull());
        assertThat(images.get(0).getAlt()).hasValueSatisfying(text -> assertThat(text).contains("logo"));
        // an image that only decorates has an empty alternative text
        assertThat(images.get(1).getAlt().orElse("")).isEmpty();
    }

    @Then("^the navigation offers (.+)$")
    public void navigationOffers(String labels) {
        assertThat(browser.find(SideNavItem.class).all()).extracting(SideNavItem::getLabel)
                .containsExactlyElementsOf(quoted(labels));
    }

    @Then("^the view of (UC-\\d{3}) is shown$")
    public void viewIsShown(String useCase) {
        assertThat(browser.view()).isInstanceOf(VIEWS.get(useCase));
    }

    @Then("the Find Owners view is shown")
    public void findOwnersIsShown() {
        viewIsShown("UC-004");
    }

    @Then("the view offers no action and no input field")
    public void noActions() {
        viewIsShown("UC-002");
        assertThat(browser.all(Button.class)).isEmpty();
        assertThat(browser.all(Anchor.class)).isEmpty();
        assertThat(browser.all(RouterLink.class)).isEmpty();
        assertThat(browser.all(Component.class)).noneMatch(HasValue.class::isInstance);
        assertThat(browser.list().getSelectionMode()).isEqualTo(Grid.SelectionMode.NONE);
    }

    // ---- owner details

    @Then("the Owner Details view shows:")
    public void ownerDetails(DataTable table) {
        assertThat(detailsShown()).containsAllEntriesOf(pairs(table));
    }

    private Map<String, String> detailsShown() {
        viewIsShown("UC-005");
        DescriptionList contact = (DescriptionList) browser.view().getChildren()
                .filter(DescriptionList.class::isInstance).findFirst().orElseThrow();
        return Map.of("name", entry(contact, "name"), "address", entry(contact, "address"),
                "city", entry(contact, "city"), "telephone", entry(contact, "telephone"));
    }

    private String entry(Component within, String label) {
        return browser.find(DescriptionList.Description.class, within).withClassName(label.replace(' ', '-')).single()
                .getText();
    }

    private List<VerticalLayout> petPanels() {
        viewIsShown("UC-005");
        return browser.find(VerticalLayout.class, browser.view()).withClassName("pet-panel").all();
    }

    private VerticalLayout petPanel(String pet) {
        List<VerticalLayout> panels =
                petPanels().stream().filter(panel -> entry(panel, "name").equals(pet)).toList();
        assertThat(panels).as("pet %s", pet).hasSize(1);
        return panels.getFirst();
    }

    @Then("the pets listed are exactly:")
    public void petsListed(DataTable table) {
        assertThat(table.row(0)).containsExactly("name", "birth date", "type");
        assertThat(petPanels().stream()
                .map(panel -> List.of(entry(panel, "name"), entry(panel, "birth date"), entry(panel, "type")))
                .toList()).isEqualTo(rows(table));
    }

    @Then("the visits listed for the pet {string} are exactly:")
    public void visitsListed(String pet, DataTable table) {
        assertVisits(browser.find(Grid.class, petPanel(pet)).single(), table);
    }

    @Then("the recorded visits shown with the form are exactly:")
    public void visitsWithForm(DataTable table) {
        viewIsShown("UC-009");
        assertVisits(browser.list(), table);
    }

    private void assertVisits(Grid<?> grid, DataTable table) {
        assertThat(browser.header(grid)).extracting(String::toLowerCase).isEqualTo(table.row(0));
        assertThat(browser.rows(grid)).isEqualTo(rows(table));
    }

    @Then("the pet {string} is shown with {string} in place of its visits")
    public void petWithoutVisits(String pet, String text) {
        VerticalLayout panel = petPanel(pet);
        assertThat(browser.find(Paragraph.class, panel).single().getText()).isEqualTo(text);
        assertThat(browser.find(Grid.class, panel).all()).isEmpty();
    }

    @Then("^the actions (.+) are offered$")
    public void actionsOffered(String actions) {
        quoted(actions).forEach(action -> browser.test(browser.button(action)).ensureComponentIsUsable());
    }

    @Then("^for each pet the actions (.+) are offered$")
    public void actionsOfferedForEachPet(String actions) {
        assertThat(petPanels()).isNotEmpty().allSatisfy(panel -> quoted(actions)
                .forEach(action -> browser.test(browser.button(action, panel)).ensureComponentIsUsable()));
    }

    // ---- lists

    @Then("^the (?:veterinarians|owners) list shows exactly:$")
    public void listShows(DataTable table) {
        assertThat(browser.header(browser.list())).isEqualTo(table.row(0));
        assertThat(browser.rows(browser.list())).isEqualTo(rows(table));
    }

    @Then("row {int} of the list shows {string}, {string}, {string}")
    public void rowShows(int row, String first, String second, String third) {
        assertThat(browser.rows(browser.list()).get(row - 1)).containsExactly(first, second, third);
    }

    @Then("the owners {string} are listed")
    public void ownersListed(String owners) {
        viewIsShown("UC-004");
        assertThat(browser.rows(browser.list())).extracting(List::getFirst)
                .containsExactlyElementsOf(names(owners));
    }

    @When(USER + "selects \"([^\"]*)\" in the list$")
    public void selectInList(String name) {
        List<String> shown = browser.rows(browser.list()).stream().map(List::getFirst).toList();
        assertThat(shown).contains(name);
        browser.select(browser.list(), shown.indexOf(name));
    }

    @Then("no list is shown")
    public void noList() {
        assertThat(browser.all(Grid.class)).isEmpty();
    }

    /** Rows are fetched for the part that scrolls into sight, when it does, and for nothing else. */
    @Then("the list loads its rows from the backend while the user scrolls")
    public void loadsWhileScrolling() {
        DataCommunicator<?> rows = browser.list().getDataCommunicator();
        assertThat(rows.getDataProvider().isInMemory()).as("list held in memory").isFalse();
        scrollTo(0, 2);
        assertThat(queries.fetchedRows()).as("rows fetched for the first two").isLessThanOrEqualTo(2);
        scrollTo(2, 2);
        assertThat(queries.fetchedRows()).as("rows fetched after scrolling by two").isEqualTo(2);
    }

    @Then("one scroll step of {int} rows fetches {int} rows")
    public void scrollStep(int step, int fetched) {
        scrollTo(0, step);
        scrollTo(step, step);
        assertThat(queries.fetchedRows()).isEqualTo(fetched);
    }

    private void scrollTo(int firstRow, int count) {
        queries.clear();
        browser.list().getDataCommunicator().setViewportRange(firstRow, count);
        browser.respond();
    }

    @Then("scrolling to the end shows {int} rows")
    public void scrollToEnd(int total) {
        DataCommunicator<?> rows = browser.list().getDataCommunicator();
        assertThat(rows.getItemCount()).isEqualTo(total);
        int step = 50;
        int shown = 0;
        // one step past the previous range each time, so every row is fetched once
        scrollTo(total, 1);
        for (int first = 0; first < total; first += step) {
            scrollTo(first, step);
            shown += queries.fetchedRows();
        }
        assertThat(shown).isEqualTo(total);
        assertThat(browser.rows(browser.list())).hasSize(total).doesNotHaveDuplicates();
    }

    // ---- error view

    @Then("the application error view is shown with the heading {string}")
    public void errorViewWithHeading(String heading) {
        assertThat(browser.view()).isInstanceOfAny(ErrorView.class, PageNotFoundView.class);
        assertThat(browser.all(H1.class)).extracting(H1::getText).containsExactly(heading);
    }

    @Then("the application error view shows the message {string}")
    public void errorViewWithMessage(String message) {
        assertThat(errorMessage()).isEqualTo(message);
    }

    private String errorMessage() {
        assertThat(browser.view()).isInstanceOfAny(ErrorView.class, PageNotFoundView.class);
        List<Paragraph> messages = browser.all(Paragraph.class);
        assertThat(messages).hasSize(1);
        return messages.getFirst().getText();
    }

    @Then("the application error view shows nothing but the heading, the message and the link {string}")
    public void errorViewShowsNothingElse(String link) {
        String message = errorMessage();
        assertThat(browser.view().getChildren())
                .hasExactlyElementsOfTypes(H1.class, Paragraph.class, RouterLink.class);
        assertThat(browser.view().getElement().getTextRecursively())
                .isEqualTo("Something happened..." + message + link);
    }

    @Then("^the message contains none of (.+)$")
    public void messageContainsNoneOf(String words) {
        quoted(words).forEach(word -> assertThat(errorMessage()).doesNotContainIgnoringCase(word));
    }

    private static List<String> quoted(String list) {
        List<String> words = java.util.regex.Pattern.compile("\"([^\"]*)\"").matcher(list).results()
                .map(result -> result.group(1)).toList();
        assertThat(words).as("quoted words in: %s", list).isNotEmpty();
        return words;
    }
}
