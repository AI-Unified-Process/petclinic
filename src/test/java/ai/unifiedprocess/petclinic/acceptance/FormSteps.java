package ai.unifiedprocess.petclinic.acceptance;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Duration;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

/** Fills in and saves the forms for owners, pets, and visits. */
public class FormSteps {

    private static final Map<String, String> VALID_OWNER = ordered(
            "First Name", "Jean", "Last Name", "Coleman", "Address", "105 N. Lake St.", "City", "Monona",
            "Telephone", "6085552654");
    private static final Map<String, String> VALID_PET = ordered(
            "Name", "Nibbles", "Birth Date", "2015-03-12", "Type", "cat");
    private static final String VALID_DESCRIPTION = "rabies shot";

    private final Database database;
    private final Desk desk;
    private final RealBrowser browser;
    private final Memory memory;

    public FormSteps(Database database, Desk desk, RealBrowser browser, Memory memory) {
        this.database = database;
        this.desk = desk;
        this.browser = browser;
        this.memory = memory;
    }

    private Window window() {
        return desk.window();
    }

    /** Saves, and remembers what was stored and what was in the form before. */
    private void save() {
        memory.beforeSave(database.customerRecords(), window().entries());
        window().save();
    }

    // Opening a form

    @Given("the clinic user is on the Register Owner screen")
    public void onTheRegisterOwnerScreen() {
        window().open(Screen.REGISTER_OWNER.address());
    }

    @Given("the clinic user is on the Edit Owner screen of {string}")
    public void onTheEditOwnerScreen(String owner) {
        memory.ownerId(database.ownerId(owner));
        window().open(Screen.EDIT_OWNER.address(memory.ownerId()));
    }

    @Given("the clinic user is on the Add Pet screen of {string}")
    public void onTheAddPetScreen(String owner) {
        memory.ownerId(database.ownerId(owner));
        window().open(Screen.ADD_PET.address(memory.ownerId()));
    }

    @Given("the clinic user is on the Edit Pet screen of {string}")
    public void onTheEditPetScreen(String pet) {
        rememberPet(pet);
        window().open(Screen.EDIT_PET.address(memory.ownerId(), memory.petId()));
    }

    @Given("the clinic user is on the Book Visit screen of {string}")
    @When("the clinic user opens the Book Visit screen of {string}")
    public void onTheBookVisitScreen(String pet) {
        rememberPet(pet);
        window().open(Screen.BOOK_VISIT.address(memory.ownerId(), memory.petId()));
    }

    private void rememberPet(String pet) {
        memory.petId(database.petId(pet));
        memory.ownerId(database.ownerIdOfPet(memory.petId()));
    }

    /** All entries are valid, so that the scenario only has to change the field that it is about. */
    @Given("the clinic user is registering a new owner")
    public void registeringANewOwner() {
        onTheRegisterOwnerScreen();
        window().fill(VALID_OWNER);
    }

    @Given("the clinic user is correcting an existing owner")
    public void correctingAnExistingOwner() {
        database.insertOwner("George Franklin");
        onTheEditOwnerScreen("George Franklin");
    }

    @Given("the clinic user is adding a pet to {string}")
    public void addingAPetTo(String owner) {
        onTheAddPetScreen(owner);
        window().fill(VALID_PET);
    }

    @Given("the clinic user is correcting the pet {string} of {string}")
    public void correctingThePet(String pet, String owner) {
        onTheEditPetScreen(pet);
        assertThat(memory.ownerId()).isEqualTo(database.ownerId(owner));
    }

    // Saving one changed field

    private void saveWith(String field, String entry) {
        window().fill(field, entry);
        save();
    }

    @When("^the clinic user tries to save without the (.+)$")
    public void triesToSaveWithoutThe(String field) {
        saveWith(field, "");
    }

    @When("^the clinic user tries to save with only spaces as (.+)$")
    public void triesToSaveWithOnlySpacesAs(String field) {
        saveWith(field, "   ");
    }

    @When("the clinic user (tries to )save(s) with the telephone number {string}")
    public void savesWithTheTelephoneNumber(String number) {
        saveWith("Telephone", number);
        rememberRegisteredOwner();
    }

    private void rememberRegisteredOwner() {
        if (memory.ownerId() == null && database.dsl().fetchExists(ai.unifiedprocess.petclinic.jooq.Tables.OWNERS)) {
            memory.ownerId(database.newestOwnerId());
        }
    }

    @When("^the clinic user (?:tries to save|saves) with a (.+) of (\\d+) characters$")
    public void savesWithATextOfLength(String field, int length) {
        saveWith(field, "x".repeat(length));
    }

    @When("^the clinic user saves with \"(.*)\" as (.+)$")
    public void savesWithTextAs(String entry, String field) {
        saveWith(field, entry);
    }

    @When("the clinic user (tries to )save(s) with the name {string}")
    public void savesWithTheName(String name) {
        saveWith("Name", name);
    }

    @When("the clinic user tries to save with the birth date {string}")
    public void triesToSaveWithTheBirthDate(String date) {
        saveWith("Birth Date", Dates.parse(date).toString());
    }

    @When("the clinic user saves with the name {string} and the birth date {string}")
    public void savesWithTheNameAndTheBirthDate(String name, String date) {
        window().fill("Name", name);
        saveWith("Birth Date", Dates.parse(date).toString());
    }

    @When("the clinic user changes only the birth date and saves")
    public void changesOnlyTheBirthDateAndSaves() {
        saveWith("Birth Date", "2011-11-11");
    }

    @When("^the (?:first )?clinic user changes the (.+) to \"(.*)\" and saves$")
    public void changesTheFieldAndSaves(String field, String value) {
        var details = new LinkedHashMap<>(window().view() instanceof ai.unifiedprocess.petclinic.owner.ui.EditPetView
                ? database.pet(memory.petId())
                : database.owner(memory.ownerId()));
        details.put(field, value);
        memory.detailsWithChange(details);
        saveWith(field, value);
    }

    /** Only a real browser can type a text that is not a date into the date field. */
    @When("the clinic user tries to save with the text {string} as birth date")
    public void triesToSaveWithTheTextAsBirthDate(String text) {
        memory.beforeSave(database.customerRecords(), window().entries());
        browser.open(Screen.ADD_PET.address(memory.ownerId()));
        var page = browser.page();
        page.getByLabel("Name", new Page.GetByLabelOptions().setExact(true)).fill(VALID_PET.get("Name"));
        page.locator("vaadin-select").click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(VALID_PET.get("Type"))).click();
        page.getByLabel("Birth Date").fill(text);
        page.keyboard().press("Tab");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Pet")).click();
        assertThat(page.locator("vaadin-date-picker")).hasAttribute("invalid", "");
    }

    // Registering and correcting owners

    @When("the clinic user registers an owner with these details:")
    public void registersAnOwnerWithTheseDetails(DataTable details) {
        window().fill(details.asMaps().getFirst());
        save();
    }

    @When("the clinic user registers the owner {string} with valid details")
    public void registersTheOwner(String owner) {
        window().fill(VALID_OWNER);
        fillName(owner);
        save();
    }

    private void fillName(String owner) {
        window().fill("First Name", owner.substring(0, owner.indexOf(' ')));
        window().fill("Last Name", owner.substring(owner.indexOf(' ') + 1));
    }

    @When("the clinic user tries to register an owner without a city")
    public void triesToRegisterWithoutACity() {
        registeringANewOwner();
        saveWith("City", "");
    }

    @When("the clinic user tries to register an owner with the telephone number {string}")
    public void triesToRegisterWithTheTelephoneNumber(String number) {
        registeringANewOwner();
        saveWith("Telephone", number);
    }

    @When("the clinic user tries to register an owner without a city and with the telephone number {string}")
    public void triesToRegisterWithoutACityAndWithTheTelephoneNumber(String number) {
        registeringANewOwner();
        window().fill("City", "");
        saveWith("Telephone", number);
    }

    @Given("the clinic user has tried to register the owner {string} with the telephone number {string}")
    public void hasTriedToRegisterTheOwner(String owner, String number) {
        registeringANewOwner();
        fillName(owner);
        saveWith("Telephone", number);
        assertThat(window().messages()).containsOnlyKeys("Telephone");
    }

    @When("the clinic user changes only the telephone number to {string} and saves")
    public void changesOnlyTheTelephoneNumber(String number) {
        saveWith("Telephone", number);
    }

    @When("the clinic user tries to correct {string} without a city")
    public void triesToCorrectWithoutACity(String owner) {
        onTheEditOwnerScreen(owner);
        saveWith("City", "");
    }

    @Given("the clinic user has changed the city to {string} but has not saved")
    public void hasChangedTheCityButNotSaved(String city) {
        memory.beforeSave(database.customerRecords(), window().entries());
        window().fill("City", city);
    }

    @When("the clinic user leaves the screen through the navigation menu")
    public void leavesTheScreen() {
        window().chooseInMenu("Home");
        assertThat(window().view()).isInstanceOf(Screen.WELCOME.view());
    }

    private Window secondWindow;

    @Given("a second clinic user has opened the same form")
    public void aSecondUserHasOpenedTheSameForm() {
        secondWindow = desk.newUser();
        secondWindow.open(window().address());
        assertThat(secondWindow.entries()).isEqualTo(window().entries());
    }

    @Given("^the second clinic user has changed the (.+) to \"(.*)\" and saved$")
    public void theSecondUserHasChangedAndSaved(String field, String value) {
        secondWindow.fill(field, value);
        secondWindow.save();
        assertThat(database.owner(memory.ownerId())).containsEntry(field, value);
    }

    // Adding and correcting pets

    @When("the clinic user adds a pet with these details:")
    public void addsAPetWithTheseDetails(DataTable details) {
        window().fill(details.asMaps().getFirst());
        save();
    }

    @When("the clinic user adds the pet {string} with valid details")
    public void addsThePet(String pet) {
        window().fill(VALID_PET);
        saveWith("Name", pet);
    }

    @When("the clinic user tries to add a pet to {string} with the name {string}")
    public void triesToAddAPet(String owner, String pet) {
        addingAPetTo(owner);
        saveWith("Name", pet);
    }

    @When("the clinic user tries to correct the pet {string} with a birth date in the future")
    public void triesToCorrectThePet(String pet) {
        onTheEditPetScreen(pet);
        saveWith("Birth Date", Dates.parse("tomorrow").toString());
    }

    // Booking visits

    private void bookVisit(String description) {
        saveWith("Description", description);
    }

    @When("the clinic user books a visit on {string} with the description {string}")
    public void booksAVisit(String date, String description) {
        window().fill("Date", Dates.parse(date).toString());
        bookVisit(description);
    }

    @When("the clinic user books a visit with the description {string} and leaves the date as it is")
    public void booksAVisitToday(String description) {
        bookVisit(description);
    }

    @When("the clinic user tries to book a visit without a description")
    public void triesToBookAVisitWithoutADescription() {
        bookVisit("");
    }

    @When("^the clinic user tries to book a visit with (nothing|only spaces) as description$")
    public void triesToBookAVisitWithAnEmptyDescription(String content) {
        bookVisit(content.equals("nothing") ? "" : "   ");
    }

    @When("the clinic user (tries to )book(s) a visit with a description of {int} characters")
    public void booksAVisitWithADescriptionOfLength(int length) {
        bookVisit("x".repeat(length));
    }

    @When("the clinic user clears the date and tries to book a visit")
    public void clearsTheDateAndTriesToBookAVisit() {
        window().fill("Date", "");
        bookVisit(VALID_DESCRIPTION);
    }

    @When("the clinic user tries to book a visit for {string} without a description")
    public void triesToBookAVisitFor(String pet) {
        onTheBookVisitScreen(pet);
        bookVisit("");
    }

    // Any successful change

    @When("the clinic user successfully registers an owner")
    public void successfullyRegistersAnOwner() {
        registeringANewOwner();
        saveSuccessfully();
    }

    @When("the clinic user successfully corrects {string}")
    public void successfullyCorrects(String owner) {
        onTheEditOwnerScreen(owner);
        window().fill("City", "Monona");
        saveSuccessfully();
    }

    @When("the clinic user successfully adds a pet")
    public void successfullyAddsAPet() {
        addingAPetTo("George Franklin");
        saveSuccessfully();
    }

    @When("the clinic user successfully corrects the pet {string}")
    public void successfullyCorrectsThePet(String pet) {
        onTheEditPetScreen(pet);
        window().fill("Birth Date", "2011-11-11");
        saveSuccessfully();
    }

    @When("the clinic user successfully books a visit for {string}")
    public void successfullyBooksAVisit(String pet) {
        onTheBookVisitScreen(pet);
        window().fill("Description", VALID_DESCRIPTION);
        saveSuccessfully();
    }

    private void saveSuccessfully() {
        save();
        assertThat(database.customerRecords()).isNotEqualTo(memory.recordsBeforeSave());
    }

    // The result of a save

    @Then("the save is rejected")
    public void theSaveIsRejected() {
        nothingIsSaved();
        assertThat(messages()).isNotEmpty();
        assertThat(window().confirmations()).isEmpty();
    }

    @Then("nothing is saved")
    public void nothingIsSaved() {
        assertThat(database.customerRecords()).isEqualTo(memory.recordsBeforeSave());
    }

    @Then("no confirmation is shown")
    public void noConfirmationIsShown() {
        assertThat(window().confirmations()).isEmpty();
    }

    @Then("a confirmation is shown")
    public void aConfirmationIsShown() {
        assertThat(window().confirmationText()).isNotBlank();
    }

    @Then("the confirmation {string} is shown")
    public void theConfirmationIsShown(String text) {
        assertThat(window().confirmationText()).isEqualTo(text);
    }

    @Then("the confirmation is shown on the record of {string}")
    public void theConfirmationIsShownOnTheRecordOf(String owner) {
        aConfirmationIsShown();
        assertThat(window().view()).isInstanceOf(Screen.OWNER_RECORD.view());
        assertThat(window().details()).containsEntry("Name", owner);
    }

    @Then("the clinic user can continue without closing it")
    public void theClinicUserCanContinue() {
        var confirmation = window().confirmations().getFirst();
        assertThat(Duration.ofMillis(confirmation.getDuration())).isPositive();

        window().choose("Edit Owner");

        assertThat(confirmation.isOpened()).isTrue();
        assertThat(window().view()).isInstanceOf(Screen.EDIT_OWNER.view());
    }

    @Then("the correction is saved")
    public void theCorrectionIsSaved() {
        assertThat(database.pet(memory.petId())).isEqualTo(memory.entriesBeforeSave());
        aConfirmationIsShown();
    }

    @Then("the visit is saved with the complete description")
    public void theVisitIsSavedWithTheCompleteDescription() {
        assertThat(database.visits(memory.petId()).getLast().getLast())
                .isEqualTo(memory.entriesBeforeSave().get("Description"));
    }

    @Then("the pet is saved with the complete name")
    public void thePetIsSavedWithTheCompleteName() {
        assertThat(database.petNames(memory.ownerId())).contains(memory.entriesBeforeSave().get("Name"));
    }

    @Then("^the owner is registered with the complete (.+)$")
    public void theOwnerIsRegisteredWithTheComplete(String field) {
        assertThat(database.owner(database.newestOwnerId()))
                .containsEntry(field, memory.entriesBeforeSave().get(field));
    }

    @Then("^the owner is registered with \"(.*)\" as (.+)$")
    public void theOwnerIsRegisteredWith(String value, String field) {
        assertThat(database.owner(database.newestOwnerId())).containsEntry(field, value);
    }

    // Messages at the fields

    private Map<String, String> messages() {
        return browser.isUsed() ? messagesInTheBrowser() : window().messages();
    }

    private Map<String, String> messagesInTheBrowser() {
        return browser.page().locator(".form > [invalid]").all().stream().collect(Collectors.toMap(
                field -> text(field, "[slot=label]"), field -> text(field, "[slot=error-message]")));
    }

    private static String text(Locator field, String part) {
        return field.locator(part).first().innerText().strip();
    }

    @Then("^the (.+) is reported as missing$")
    public void theFieldIsReportedAsMissing(String field) {
        assertThat(messages()).containsOnlyKeys(field);
        assertThat(messages().get(field)).containsAnyOf("blank", "required");
    }

    @Then("^the (Telephone|Birth Date) is reported as not valid$")
    public void theFieldIsReportedAsNotValid(String field) {
        assertThat(messages()).containsOnlyKeys(field);
        assertThat(messages().get(field)).isNotBlank().doesNotContain("blank", "required");
    }

    @Then("the Name is reported as already used by this owner")
    public void theNameIsReportedAsAlreadyUsed() {
        assertThat(messages()).containsOnlyKeys("Name");
        assertThat(messages().get("Name")).contains("already in use");
    }

    @Then("the only message at the field {string} is {string}")
    public void theOnlyMessageAtTheFieldIs(String field, String message) {
        assertThat(messages()).containsEntry(field, message);
    }

    @Then("the field {string} reports {string}")
    public void theFieldReports(String field, String message) {
        assertThat(messages()).containsEntry(field, message);
    }

    @Then("a message is shown at the field {string}")
    public void aMessageIsShownAtTheField(String field) {
        assertThat(messages()).containsKey(field);
        assertThat(messages().get(field)).isNotBlank();
    }

    @Then("no other field has a message")
    public void noOtherFieldHasAMessage() {
        assertThat(messages()).hasSize(1);
    }

    @Then("all other entries are still in the form")
    public void allOtherEntriesAreStillInTheForm() {
        assertThat(window().entries()).isEqualTo(memory.entriesBeforeSave()).hasSizeGreaterThan(1);
    }

    @Then("the field {string} still contains {string}")
    public void theFieldStillContains(String field, String entry) {
        assertThat(window().entry(field)).isEqualTo(entry);
    }

    // The content of a form

    @Then("the form contains:")
    public void theFormContains(DataTable details) {
        assertThat(window().entries()).isEqualTo(details.asMaps().getFirst());
    }

    @Then("these fields are shown in this order and are empty:")
    public void theseFieldsAreShownAndEmpty(List<String> fields) {
        assertThat(window().fields()).isEqualTo(fields);
        assertThat(window().entries().values()).containsOnly("");
    }

    @Then("the field(s) {string} are shown in this order")
    public void theFieldsAreShownInThisOrder(String fields) {
        assertThat(window().fields()).containsExactly(fields.split(", "));
    }

    @Then("the field {string} contains today's date")
    public void theFieldContainsTodaysDate(String field) {
        assertThat(window().entry(field)).isEqualTo(LocalDate.now().toString());
    }

    @Then("the owner {string} is shown for reading only")
    public void theOwnerIsShownForReadingOnly(String owner) {
        assertThat(window().details()).containsEntry("Owner", owner);
        assertThat(window().fields()).doesNotContain("Owner");
    }

    @Then("the offered pet types are, in this order:")
    public void theOfferedPetTypesAre(List<String> types) {
        assertThat(window().offers("Type")).isEqualTo(types);
    }

    /** A selection has no text input, and it refuses a value that it does not offer. */
    @Then("only an offered pet type can be selected")
    public void onlyAnOfferedPetTypeCanBeSelected() {
        assertThat(window().field("Type")).isInstanceOf(com.vaadin.flow.component.select.Select.class);
        browser.open(Screen.ADD_PET.address(memory.ownerId()));
        var type = browser.page().locator("vaadin-select");
        type.click();
        browser.page().keyboard().type("unicorn");
        browser.page().keyboard().press("Escape");
        assertThat(type.locator("input:not([type=hidden])")).hasCount(0);
        assertThat(type).not().containsText("unicorn");
    }

    private static Map<String, String> ordered(String... labelsAndValues) {
        var map = new LinkedHashMap<String, String>();
        for (int i = 0; i < labelsAndValues.length; i += 2) {
            map.put(labelsAndValues[i], labelsAndValues[i + 1]);
        }
        return map;
    }
}
