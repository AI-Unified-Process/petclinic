package ai.unifiedprocess.petclinic.features;

import ai.unifiedprocess.petclinic.owner.ui.FindOwnersByLastNameView;
import ai.unifiedprocess.petclinic.owner.ui.UpdateOwnerView;
import ai.unifiedprocess.petclinic.owner.ui.ViewOwnerDetailsView;
import ai.unifiedprocess.petclinic.pet.domain.Pet;
import ai.unifiedprocess.petclinic.pet.domain.PetRepository;
import ai.unifiedprocess.petclinic.pet.domain.PetType;
import ai.unifiedprocess.petclinic.pet.ui.AddPetToOwnerView;
import ai.unifiedprocess.petclinic.pet.ui.UpdatePetView;
import ai.unifiedprocess.petclinic.vet.ui.ViewVeterinariansView;
import ai.unifiedprocess.petclinic.visit.ui.BookVisitForPetView;
import ai.unifiedprocess.petclinic.welcome.ui.ViewWelcomePageView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.router.RouterLink;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static ai.unifiedprocess.demo.petclinic.database.Tables.OWNERS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.PETS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.TYPES;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VETS;
import static ai.unifiedprocess.demo.petclinic.database.Tables.VISITS;
import static java.util.stream.Collectors.toSet;
import static org.jooq.impl.DSL.name;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The steps of the use case and test case features, executed on the server-side
 * views without a browser.
 *
 * <p>Every scenario runs in a transaction that is rolled back, like the tests
 * based on {@code PetClinicTestBase}.
 */
public class ClinicSteps extends SpringBrowserlessTest {

    private static final int UNKNOWN_ID = 99999;
    private static final String VISIT_SEPARATOR = " \u2014 ";
    private static final Pattern ADDED = Pattern.compile("(\\d+) added (owner|pet|visit)");

    private static final Map<String, Class<? extends Component>> VIEW_OF_USE_CASE = Map.of(
            "UC-002", ViewVeterinariansView.class,
            "UC-006", UpdateOwnerView.class,
            "UC-007", AddPetToOwnerView.class,
            "UC-008", UpdatePetView.class,
            "UC-009", BookVisitForPetView.class);

    @Autowired
    private ClinicData data;
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionStatus transaction;
    private ExecutorService otherClinicUser;

    @Before
    public void open() {
        transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
        initVaadinEnvironment();
    }

    @After
    public void close() throws Exception {
        try {
            cleanVaadinEnvironment();
        } finally {
            transactionManager.rollback(transaction);
            if (otherClinicUser != null) {
                removeCommittedPets();
            }
        }
    }

    // --- Given: what is on record -------------------------------------------------

    @Given("the clinic's reference data is on record")
    public void referenceDataIsOnRecord() {
        assertEquals(List.of(10, 13, 4, 6), Stream.<Table<?>>of(OWNERS, PETS, VISITS, VETS)
                .map(table -> data.dsl().fetchCount(table)).toList(), "owners, pets, visits, veterinarians");
    }

    @Given("the owner {string}, {string}, {string}, {string} is on record")
    public void ownerIsOnRecord(String fullName, String address, String city, String telephone) {
        data.ownerOnRecord(fullName, address, city, telephone);
    }

    @Given("exactly these owners are on record:")
    public void exactlyTheseOwners(DataTable table) {
        List<Map<String, String>> owners = table.asMaps();
        data.onlyTheseOwners(owners.stream().map(o -> o.get("first name") + " " + o.get("last name")).toList());
        for (Map<String, String> owner : owners) {
            String fullName = owner.get("first name") + " " + owner.get("last name");
            data.ownerOnRecord(fullName, owner.get("address"), owner.get("city"), owner.get("telephone"));
            List<String> pets = Values.list(owner.get("pets"));
            data.onlyThesePets(fullName, pets);
            List<String> present = data.petNames(fullName);
            pets.stream().filter(pet -> !present.contains(pet))
                    .forEach(pet -> data.petOnRecord(fullName, pet, LocalDate.of(2020, 1, 1), "cat"));
        }
    }

    @Given("{string} is the only owner on record")
    public void onlyOwner(String fullName) {
        data.onlyTheseOwners(List.of(fullName));
    }

    @Given("no owner is on record")
    public void noOwner() {
        data.onlyTheseOwners(List.of());
    }

    @Given("{string} is the only owner whose last name starts with {string}")
    public void onlyOwnerWithPrefix(String fullName, String prefix) {
        assertEquals(List.of(fullName), data.dsl().selectFrom(OWNERS).where(OWNERS.LAST_NAME.startsWith(prefix))
                .fetch(owner -> owner.getFirstName() + " " + owner.getLastName()));
    }

    @Given("no owner's last name starts with {string}")
    public void noOwnerWithPrefix(String prefix) {
        assertFalse(data.dsl().fetchExists(OWNERS, OWNERS.LAST_NAME.startsWith(prefix)));
    }

    @Given("the pet types {string} are configured")
    public void petTypes(String types) {
        assertEquals(Set.copyOf(Values.list(types)), data.dsl().select(TYPES.NAME).from(TYPES).fetchSet(TYPES.NAME));
    }

    @Given("{string} owns exactly these pets:")
    public void ownsExactly(String owner, DataTable table) {
        List<Map<String, String>> pets = table.asMaps();
        data.onlyThesePets(owner, pets.stream().map(pet -> pet.get("name")).toList());
        pets.forEach(pet ->
                data.petOnRecord(owner, pet.get("name"), Values.date(pet.get("birth date")), pet.get("type")));
    }

    @Given("{string} also owns the pet {string}, a {word} born on {word}")
    public void alsoOwns(String owner, String pet, String type, String birthDate) {
        data.petOnRecord(owner, pet, Values.date(birthDate), type);
    }

    @Given("the pet {string} of {string} has exactly these visits:")
    public void hasExactlyTheseVisits(String pet, String owner, DataTable table) {
        data.removeVisits(data.petId(pet, owner));
        theseVisitsAreBooked(pet, owner, table);
    }

    @Given("these visits are booked for the pet {string} of {string} in this order:")
    public void theseVisitsAreBooked(String pet, String owner, DataTable table) {
        Integer petId = data.petId(pet, owner);
        Values.rows(table).forEach(row -> data.visitOnRecord(petId, Values.date(row.get(0)), row.get(1)));
    }

    /** Recorded in reverse, so that no list is in order by accident. */
    @Given("these veterinarians are on record:")
    public void theseVeterinarians(DataTable table) {
        data.removeVets();
        Values.rows(table).reversed()
                .forEach(row -> data.vetOnRecord(row.get(0), row.get(1), Values.list(row.get(2))));
    }

    @Given("the veterinarian {string} {string} with the specialties {string} is on record")
    public void veterinarian(String firstName, String lastName, String specialties) {
        data.vetOnRecord(firstName, lastName, Values.list(specialties));
    }

    @Given("{int} more veterinarians are on record")
    public void moreVeterinarians(int count) {
        var insert = data.dsl().insertInto(VETS, VETS.FIRST_NAME, VETS.LAST_NAME);
        for (int i = 0; i < count; i++) {
            insert = insert.values("Extra", "Zulu%04d".formatted(i));
        }
        insert.execute();
        data.prepared();
    }

    @Given("no veterinarian is on record")
    public void noVeterinarian() {
        data.removeVets();
    }

    @Given("the {word} cannot be read from the database")
    public void cannotBeRead(String what) {
        Table<?> table = what.equals("owners") ? OWNERS : VETS;
        data.dsl().alterTable(table).renameTo(name(table.getName() + "_unavailable")).execute();
        data.markUnreadable();
    }

    @Given("nobody is logged in")
    public void nobodyIsLoggedIn() {
        // The application has no login to leave out: C-010 in docs/quality.feature checks it.
    }

    @Given("another Clinic User changes {string} to {string}, {string}, {string}, {string}")
    public void anotherUserChangesOwner(String fullName, String newName, String address, String city, String telephone) {
        assertEquals(1, data.dsl().update(OWNERS)
                .set(OWNERS.FIRST_NAME, newName.split(" ")[0]).set(OWNERS.LAST_NAME, newName.split(" ")[1])
                .set(OWNERS.ADDRESS, address).set(OWNERS.CITY, city).set(OWNERS.TELEPHONE, telephone)
                .where(OWNERS.ID.eq(data.ownerId(fullName))).execute());
        data.prepared();
    }

    @Given("another Clinic User changes the pet {string} of {string} to {string}, a {word} born on {word}")
    public void anotherUserChangesPet(String pet, String owner, String newName, String type, String birthDate) {
        assertEquals(1, data.dsl().update(PETS)
                .set(PETS.NAME, newName).set(PETS.TYPE_ID, data.typeId(type)).set(PETS.BIRTH_DATE, Values.date(birthDate))
                .where(PETS.ID.eq(data.petId(pet, owner))).execute());
        data.prepared();
    }

    // --- Where the user is ----------------------------------------------------------

    @Given("the {actor} is on the welcome page")
    public void isOnWelcomePage(String actor) {
        navigate(ViewWelcomePageView.class);
    }

    @Given("the {actor} is on the Find Owners view")
    public void isOnFindOwners(String actor) {
        navigate(FindOwnersByLastNameView.class);
    }

    @Given("the {actor} is on the details of {string}")
    @When("the {actor} opens the details of {string}")
    public void opensDetails(String actor, String owner) {
        go("owners/" + data.ownerId(owner));
    }

    @When("the {actor} opens the address {string}")
    public void opensAddress(String actor, String address) {
        go(address.startsWith("/") ? address.substring(1) : address);
    }

    @When("the {actor} opens the veterinarians list")
    public void opensVeterinarians(String actor) {
        go("vets");
    }

    @When("the {actor} opens the details of an owner that does not exist")
    public void opensUnknownOwner(String actor) {
        go("owners/" + UNKNOWN_ID);
    }

    @When("the {actor} opens the edit form of an owner that does not exist")
    public void opensEditFormOfUnknownOwner(String actor) {
        go("owners/" + UNKNOWN_ID + "/edit");
    }

    @When("the {actor} opens the pet form of an owner that does not exist")
    public void opensPetFormOfUnknownOwner(String actor) {
        go("owners/" + UNKNOWN_ID + "/pets/new");
    }

    @When("the {actor} opens the {petForm} form of the pet {string} under an owner that does not exist")
    public void opensPetUnderUnknownOwner(String actor, String form, String pet) {
        go("owners/" + UNKNOWN_ID + "/pets/" + data.petId(pet) + form);
    }

    @When("the {actor} opens the {petForm} form of the pet {string} under the owner {string}")
    public void opensPetUnderOwner(String actor, String form, String pet, String owner) {
        go("owners/" + data.ownerId(owner) + "/pets/" + data.petId(pet) + form);
    }

    @When("the {actor} opens the {petForm} form of a pet that does not exist under {string}")
    public void opensUnknownPet(String actor, String form, String owner) {
        go("owners/" + data.ownerId(owner) + "/pets/" + UNKNOWN_ID + form);
    }

    // --- What the user does -----------------------------------------------------------

    @When("the {actor} follows the navigation link {string}")
    public void followsNavigationLink(String actor, String label) {
        data.rememberBeforeAction();
        test(find(SideNav.class).single()).clickItem(label);
        roundTrip();
    }

    @When("the {actor} follows the link {string}")
    public void followsLink(String actor, String text) {
        data.rememberBeforeAction();
        test(find(RouterLink.class).withText(text).single()).click();
    }

    @When("the {actor} chooses {string}")
    public void chooses(String actor, String action) {
        click(find(Button.class).withText(action).single());
    }

    @When("the {actor} chooses {string} next to the pet {string}")
    public void choosesNextToPet(String actor, String action, String pet) {
        click(find(Button.class).withText(action).from(petCard(pet)).single());
    }

    @When("the {actor} enters:")
    public void enters(String actor, DataTable table) {
        data.rememberBeforeAction();
        Values.fields(table).forEach(this::enter);
    }

    @When("the {actor} enters a valid owner")
    public void entersValidOwner(String actor) {
        data.rememberBeforeAction();
        enter("First Name", "Jane");
        enter("Last Name", "Whitfield");
        enter("Address", "123 Oak St");
        enter("City", "Madison");
        enter("Telephone", "5551234567");
    }

    @When("the {actor} enters {int} + {int} characters into {string}")
    public void entersCharacters(String actor, int length, int more, String field) {
        data.rememberBeforeAction();
        enter(field, "N".repeat(length + more));
    }

    @When("the {actor} enters {int} characters surrounded by spaces into {string}")
    public void entersCharactersWithSpaces(String actor, int length, String field) {
        data.rememberBeforeAction();
        enter(field, "\"  " + "N".repeat(length) + "  \"");
    }

    @When("the {actor} submits the form")
    public void submits(String actor) {
        click(find(Button.class).all().stream()
                .filter(button -> button.getThemeNames().contains("primary"))
                .reduce((one, two) -> {
                    throw new AssertionError("More than one primary button");
                })
                .orElseThrow(() -> new AssertionError("No primary button to submit with")));
    }

    @When("the {actor} cancels")
    public void cancels(String actor) {
        chooses(actor, "Cancel");
    }

    /** Greedy on purpose: a search term may itself be quoted to keep its spaces. */
    @When("^the (?:Visitor|Clinic User) searches for \"(.*)\"$")
    public void searches(String term) {
        data.rememberBeforeAction();
        navigate(FindOwnersByLastNameView.class);
        enter("Last name", term);
        submits("Clinic User");
    }

    @When("the {actor} selects {string} in the list")
    public void selects(String actor, String ownerName) {
        data.rememberBeforeAction();
        Grid<?> grid = find(Grid.class).single();
        for (int row = 0; row < test(grid).size(); row++) {
            if (ownerName.equals(test(grid).getCellText(row, 0))) {
                test(grid).clickRow(row);
                return;
            }
        }
        throw new AssertionError("No row for " + ownerName);
    }

    /**
     * A real race: the other user's transaction holds the name uncommitted while
     * the view checks it, and commits once the view is inside its write. The view's
     * check cannot see the name, so only the write can reject it.
     */
    @When("the {actor} submits the form while another Clinic User records the pet {string} for {string}")
    public void submitsDuringRace(String actor, String pet, String owner) throws Exception {
        Integer ownerId = data.ownerId(owner);
        PetType dog = petRepository.findAllTypes().stream()
                .filter(type -> type.name().equals("dog")).findFirst().orElseThrow();
        Thread thisClinicUser = Thread.currentThread();
        CountDownLatch recorded = new CountDownLatch(1);
        otherClinicUser = Executors.newSingleThreadExecutor();
        Future<?> competingWrite = otherClinicUser.submit(() -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    petRepository.insert(new Pet(null, pet, LocalDate.of(2021, 3, 3), dog, ownerId));
                    recorded.countDown();
                    awaitPetWriteOf(thisClinicUser);
                }));
        assertTrue(recorded.await(10, TimeUnit.SECONDS), "The other Clinic User could not record the pet");
        submits(actor);
        competingWrite.get(10, TimeUnit.SECONDS);
    }

    // --- Then: what the user sees --------------------------------------------------------

    @Then("the welcome page is shown with the clinic logo and a decorative image")
    public void welcomePageIsShown() {
        find(ViewWelcomePageView.class).single();
        assertEquals(Set.of("images/petclinic-logo.svg", "images/pets.png"),
                find(Image.class).all().stream().map(Image::getSrc).collect(toSet()));
    }

    @Then("the navigation offers {string}, {string}, {string}, {string}")
    public void navigationOffers(String one, String two, String three, String four) {
        assertEquals(List.of(one, two, three, four),
                find(SideNavItem.class).all().stream().map(SideNavItem::getLabel).toList());
    }

    @Then("the view of {word} is shown")
    public void viewIsShown(String useCase) {
        find(VIEW_OF_USE_CASE.get(useCase)).single();
    }

    @Then("the Find Owners view is shown")
    public void findOwnersIsShown() {
        find(FindOwnersByLastNameView.class).single();
    }

    @Then("the notification {string} is shown")
    public void notificationIsShown(String text) {
        List<String> shown = find(Notification.class).all().stream().map(n -> test(n).getText()).toList();
        assertTrue(shown.contains(text), "Expected the notification '" + text + "', got " + shown);
    }

    @Then("the Owner Details view shows:")
    public void ownerDetailsShow(DataTable table) {
        List<String> lines = find(Paragraph.class).from(find(ViewOwnerDetailsView.class).single()).all().stream()
                .map(Paragraph::getText).limit(4).toList();
        Map<String, String> shown = Map.of("name", lines.get(0), "address", lines.get(1),
                "city", lines.get(2), "telephone", lines.get(3));
        Values.fields(table).forEach((field, value) -> assertEquals(value, shown.get(field), field));
    }

    @Then("the pets listed are exactly:")
    public void petsListed(DataTable table) {
        assertEquals(Values.rows(table), petHeadings().stream().map(heading -> {
            List<String> lines = petLines(heading.getText());
            return List.of(heading.getText(),
                    lines.get(0).replace("Birth Date: ", ""), lines.get(1).replace("Type: ", ""));
        }).toList());
    }

    @Then("the visits listed for the pet {string} are exactly:")
    public void visitsListed(String pet, DataTable table) {
        assertEquals(visitLines(table), onlyVisits(petLines(pet)));
    }

    @Then("the pet {string} is shown with {string} in place of its visits")
    public void petWithoutVisits(String pet, String text) {
        assertTrue(petLines(pet).contains(text), "Expected '" + text + "', got " + petLines(pet));
        assertEquals(List.of(), onlyVisits(petLines(pet)));
    }

    @Then("the recorded visits shown with the form are exactly:")
    public void visitsWithForm(DataTable table) {
        assertEquals(visitLines(table), onlyVisits(find(Paragraph.class)
                .from(find(BookVisitForPetView.class).single()).all().stream().map(Paragraph::getText).toList()));
    }

    @Then("the actions {string}, {string} are offered")
    public void actionsOffered(String one, String two) {
        find(Button.class).withText(one).single();
        find(Button.class).withText(two).single();
    }

    @Then("for each pet the actions {string}, {string} are offered")
    public void petActionsOffered(String one, String two) {
        assertFalse(petHeadings().isEmpty());
        for (H3 heading : petHeadings()) {
            find(Button.class).withText(one).from(petCard(heading.getText())).single();
            find(Button.class).withText(two).from(petCard(heading.getText())).single();
        }
    }

    // --- Then: forms -----------------------------------------------------------------------

    @Then("the form shows:")
    public void formShows(DataTable table) {
        Values.fields(table).forEach((label, expected) -> {
            switch (field(label)) {
                case TextField text -> assertEquals(Values.text(expected), text.getValue(), label);
                case DatePicker date -> assertEquals(Values.date(expected), date.getValue(), label);
                case ComboBox<?> type -> assertEquals(Values.text(expected),
                        type.getValue() == null ? "" : ((PetType) type.getValue()).name(), label);
                default -> throw new AssertionError("Unexpected field " + label);
            }
        });
    }

    @Then("the form has exactly the fields {}")
    public void formHasExactly(String labels) {
        assertEquals(Values.list(labels.replace("\"", "")), fields().stream().map(ClinicSteps::label).toList());
    }

    @Then("the form names the {word} {string}")
    public void formNames(String what, String name) {
        assertTrue(find(Paragraph.class).all().stream().anyMatch(p -> p.getText().endsWith(name)),
                "Expected the form to name the " + what + " " + name);
    }

    @Then("the field {string} is rejected")
    public void fieldIsRejected(String label) {
        assertTrue(validation(label).isInvalid(), label + " is not rejected");
        assertFalse(validation(label).getErrorMessage().isBlank(), label + " shows no error message");
    }

    @Then("only the field {string} is rejected")
    public void onlyFieldIsRejected(String label) {
        fieldIsRejected(label);
        assertEquals(List.of(label), fields().stream().filter(f -> ((HasValidation) f).isInvalid())
                .map(ClinicSteps::label).toList());
    }

    @Then("the field {string} shows the error {string}")
    public void fieldShowsError(String label, String error) {
        assertTrue(validation(label).isInvalid(), label + " is not rejected");
        assertEquals(error, validation(label).getErrorMessage());
    }

    @Then("the error of the field {string} states the maximum length {int}")
    public void errorStatesLength(String label, int length) {
        assertTrue(validation(label).getErrorMessage().contains(Integer.toString(length)),
                validation(label).getErrorMessage());
    }

    @Then("the field {string} shows no error")
    public void fieldShowsNoError(String label) {
        assertFalse(validation(label).isInvalid(), label + " is rejected");
    }

    @Then("the field {string} still holds {int} characters")
    public void fieldHolds(String label, int length) {
        assertEquals(length, ((TextField) field(label)).getValue().length());
    }

    @Then("the field {string} offers exactly {string} in this order")
    public void fieldOffers(String label, String options) {
        assertEquals(Values.list(options), offered(label));
    }

    @Then("the field {string} accepts no value outside the configured pet types")
    public void fieldAcceptsOnlyTypes(String label) {
        assertFalse(((ComboBox<?>) field(label)).isAllowCustomValue());
        assertEquals(data.dsl().select(TYPES.NAME).from(TYPES).fetchSet(TYPES.NAME), Set.copyOf(offered(label)));
    }

    @Then("the field {string} cannot be cleared")
    public void fieldCannotBeCleared(String label) {
        assertFalse(((ComboBox<?>) field(label)).isClearButtonVisible());
    }

    // --- Then: lists -----------------------------------------------------------------------

    @Then("the owners list shows exactly:")
    @Then("the veterinarians list shows exactly:")
    public void listShowsExactly(DataTable table) {
        Grid<?> grid = find(Grid.class).single();
        assertEquals(table.row(0), grid.getColumns().stream().map(Grid.Column::getHeaderText).toList());
        assertEquals(Values.rows(table), gridRows(grid));
    }

    @Then("the owners {string} are listed")
    public void ownersAreListed(String names) {
        assertEquals(Values.list(names), gridRows(find(Grid.class).single()).stream().map(List::getFirst).toList());
    }

    @Then("row {int} of the list shows {string}, {string}, {string}")
    public void rowShows(int row, String one, String two, String three) {
        assertEquals(List.of(one, two, three), gridRows(find(Grid.class).single()).get(row - 1));
    }

    @Then("scrolling to the end shows {int} rows")
    public void showsRows(int count) {
        assertEquals(count, test(find(Grid.class).single()).size());
    }

    @Then("the list loads its rows from the backend while the user scrolls")
    public void loadsLazily() {
        assertFalse(find(Grid.class).single().getDataProvider().isInMemory());
    }

    @Then("one scroll step of {int} rows fetches {int} rows")
    public void scrollStep(int step, int fetched) {
        @SuppressWarnings("unchecked")
        DataProvider<Object, Object> provider =
                (DataProvider<Object, Object>) find(Grid.class).single().getDataProvider();
        assertEquals(fetched, provider.fetch(new Query<>(step, step, List.of(), null, null)).count());
    }

    @Then("no list is shown")
    public void noList() {
        assertTrue(find(Grid.class).all().isEmpty());
    }

    @Then("the view offers no action and no input field")
    public void noActionAndNoInput() {
        Component view = (Component) getCurrentView();
        assertTrue(find(Button.class).from(view).all().isEmpty());
        assertEquals(List.of(), fields());
        for (Object column : find(Grid.class).single().getColumns()) {
            assertEquals(null, ((Grid.Column<?>) column).getEditorComponent());
        }
    }

    // --- Then: the error view ------------------------------------------------------------------

    @Then("the application error view is shown with the heading {string}")
    public void errorViewIsShown(String heading) {
        assertEquals(heading, find(H2.class).from((Component) getCurrentView()).single().getText());
        assertEquals("Back to Home", find(RouterLink.class).from((Component) getCurrentView()).single().getText());
    }

    @Then("the application error view shows the message {string}")
    public void errorViewShows(String message) {
        errorViewIsShown("Something happened...");
        assertEquals(message, errorMessage());
    }

    @Then("the application error view shows nothing but the heading, the message and the link {string}")
    public void errorViewShowsNothingBut(String link) {
        Component panel = find(H2.class).from((Component) getCurrentView()).single().getParent().orElseThrow();
        assertEquals(List.of(H2.class, Paragraph.class, RouterLink.class),
                panel.getChildren().<Class<?>>map(Component::getClass).toList());
    }

    @Then("the message contains none of {}")
    public void messageContainsNone(String words) {
        Values.list(words.replace("\"", "")).forEach(word ->
                assertFalse(errorMessage().toLowerCase().contains(word.toLowerCase()), errorMessage()));
    }

    // --- Then: what is recorded -------------------------------------------------------------------

    @Then("no data has changed")
    public void noDataHasChanged() {
        assertEquals(data.before(), data.snapshot());
    }

    @Then("exactly {int} owner was added")
    @Then("exactly {int} owners were added")
    public void ownersWereAdded(int count) {
        assertEquals(data.before().get("owners").size() + count, data.snapshot().get("owners").size());
    }

    @Then("^nothing has changed except ((?:\\d+ added \\w+(?: and )?)+)$")
    public void nothingChangedExceptAdditions(String additions) {
        Map<String, Integer> added = new java.util.HashMap<>();
        Matcher matcher = ADDED.matcher(additions);
        while (matcher.find()) {
            added.put(matcher.group(2) + "s", Integer.valueOf(matcher.group(1)));
        }
        Map<String, List<Record>> now = data.snapshot();
        data.before().forEach((table, rows) -> {
            List<Record> more = new ArrayList<>(now.get(table));
            assertTrue(more.containsAll(rows), "Existing " + table + " were changed or removed");
            more.removeAll(rows);
            assertEquals(added.getOrDefault(table, 0), more.size(), "Added " + table);
        });
    }

    @Then("nothing has changed except the owner {string}")
    public void nothingChangedExceptOwner(String owner) {
        assertUnchangedExcept("owners", data.ownerId(owner));
    }

    @Then("nothing has changed except the pet {string} of {string}")
    public void nothingChangedExceptPet(String pet, String owner) {
        assertUnchangedExcept("pets", data.petId(pet, owner));
    }

    @Then("the recorded owner {string} {string} is exactly:")
    public void recordedOwner(String firstName, String lastName, DataTable table) {
        var owner = data.dsl().selectFrom(OWNERS)
                .where(OWNERS.FIRST_NAME.eq(firstName)).and(OWNERS.LAST_NAME.eq(lastName)).fetchSingle();
        Values.fields(table).forEach((field, value) -> assertEquals(value, owner.get(field), field));
    }

    @Then("the new owner has an identifier no other owner has")
    public void newIdentifier() {
        List<Record> added = new ArrayList<>(data.snapshot().get("owners"));
        added.removeAll(data.before().get("owners"));
        assertEquals(1, added.size());
        assertFalse(data.before().get("owners").stream()
                .anyMatch(owner -> owner.get(OWNERS.ID).equals(added.getFirst().get(OWNERS.ID))));
    }

    @Then("{string} has exactly {int} recorded pet {string}")
    public void recordedPets(String owner, int count, String pet) {
        assertEquals(count, data.petNames(owner).stream().filter(pet::equals).count());
    }

    @Then("^the pet \"([^\"]*)\" of \"([^\"]*)\" has a recorded visit \"([^\"]*)\" on (.+)$")
    public void recordedVisit(String pet, String owner, String description, String date) {
        assertTrue(data.dsl().fetchExists(VISITS, VISITS.PET_ID.eq(data.petId(pet, owner))
                .and(VISITS.DESCRIPTION.eq(description)).and(VISITS.VISIT_DATE.eq(Values.date(date)))));
    }

    // --- Helpers ---------------------------------------------------------------------------------

    private void go(String path) {
        data.rememberBeforeAction();
        UI.getCurrent().navigate(path);
        roundTrip();
    }

    private void click(Button button) {
        data.rememberBeforeAction();
        test(button).click();
        roundTrip();
    }

    /** Sets the value on the component: the browser's own limits must not be what rejects it. */
    private void enter(String label, String cell) {
        switch (field(label)) {
            case TextField text -> text.setValue(Values.text(cell));
            case DatePicker date -> date.setValue(Values.date(cell));
            case ComboBox<?> type -> {
                if (Values.text(cell).isEmpty()) {
                    type.clear();
                } else {
                    test(type).selectItem(Values.text(cell));
                }
            }
            default -> throw new AssertionError("Unexpected field " + label);
        }
    }

    private List<Component> fields() {
        Component view = (Component) getCurrentView();
        List<Component> fields = new ArrayList<>(find(TextField.class).from(view).all());
        fields.addAll(find(DatePicker.class).from(view).all());
        fields.addAll(find(ComboBox.class).from(view).all());
        return fields;
    }

    private Component field(String label) {
        return fields().stream().filter(field -> label.equals(label(field))).findFirst()
                .orElseThrow(() -> new AssertionError("No field '" + label + "' on the current view"));
    }

    private HasValidation validation(String label) {
        return (HasValidation) field(label);
    }

    private static String label(Component field) {
        return ((HasLabel) field).getLabel();
    }

    private List<String> offered(String label) {
        return ((ComboBox<?>) field(label)).getListDataView().getItems()
                .map(type -> ((PetType) type).name()).toList();
    }

    private List<List<String>> gridRows(Grid<?> grid) {
        List<List<String>> rows = new ArrayList<>();
        for (int row = 0; row < test(grid).size(); row++) {
            List<String> cells = new ArrayList<>();
            for (int column = 0; column < grid.getColumns().size(); column++) {
                cells.add(test(grid).getCellText(row, column));
            }
            rows.add(cells);
        }
        return rows;
    }

    private List<H3> petHeadings() {
        return find(H3.class).withClassName("pet-name").all();
    }

    private Component petCard(String pet) {
        return petHeadings().stream().filter(heading -> heading.getText().equals(pet)).findFirst()
                .orElseThrow(() -> new AssertionError("The pet " + pet + " is not listed"))
                .getParent().orElseThrow();
    }

    private List<String> petLines(String pet) {
        return find(Paragraph.class).from(petCard(pet)).all().stream().map(Paragraph::getText).toList();
    }

    private static List<String> onlyVisits(List<String> lines) {
        return lines.stream().filter(line -> line.contains(VISIT_SEPARATOR)).toList();
    }

    private static List<String> visitLines(DataTable table) {
        return Values.rows(table).stream().map(row -> Values.date(row.get(0)) + VISIT_SEPARATOR + row.get(1)).toList();
    }

    private String errorMessage() {
        return find(Paragraph.class).from((Component) getCurrentView()).single().getText();
    }

    private void assertUnchangedExcept(String changedTable, Integer changedId) {
        Map<String, List<Record>> now = data.snapshot();
        data.before().forEach((table, rows) -> {
            List<Record> was = new ArrayList<>(rows);
            List<Record> is = new ArrayList<>(now.get(table));
            if (table.equals(changedTable)) {
                was.removeIf(row -> changedId.equals(row.get("id")));
                is.removeIf(row -> changedId.equals(row.get("id")));
            }
            assertEquals(was, is, table);
        });
    }

    /** Waits until the given thread is inside {@link PetRepository}'s write, past the view's check. */
    private static void awaitPetWriteOf(Thread clinicUser) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (Arrays.stream(clinicUser.getStackTrace()).noneMatch(frame ->
                frame.getClassName().equals(PetRepository.class.getName())
                        && Set.of("insert", "update").contains(frame.getMethodName()))) {
            if (System.nanoTime() > deadline) {
                throw new AssertionError("The view never reached its write");
            }
            Thread.onSpinWait();
        }
    }

    /** The other user committed outside the scenario's transaction; the seed data ends with pet 13. */
    private void removeCommittedPets() throws Exception {
        DSLContext dsl = data.dsl();
        try {
            otherClinicUser.submit(() -> new TransactionTemplate(transactionManager).executeWithoutResult(
                    status -> dsl.deleteFrom(PETS).where(PETS.ID.gt(13)).execute())).get(10, TimeUnit.SECONDS);
        } finally {
            otherClinicUser.shutdown();
        }
    }
}
