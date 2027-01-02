package ai.unifiedprocess.petclinic.acceptance;

import ai.unifiedprocess.petclinic.shared.ui.ErrorView;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.microsoft.playwright.Response;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Paragraph;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class FailureSteps {

    private final Database database;
    private final Desk desk;
    private final RealBrowser browser;
    private final ListAppender<ILoggingEvent> log = new ListAppender<>();

    private Map<String, Object> recordsBeforeFailure;

    public FailureSteps(Database database, Desk desk, RealBrowser browser) {
        this.database = database;
        this.desk = desk;
        this.browser = browser;
    }

    private Window window() {
        return desk.window();
    }

    @Before
    public void listenToTheServerLog() {
        log.start();
        rootLogger().addAppender(log);
    }

    @After
    public void stopListeningToTheServerLog() {
        rootLogger().detachAppender(log);
    }

    private static Logger rootLogger() {
        return (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
    }

    @When("a visitor opens the error demonstration")
    @Given("the error page is shown to a visitor")
    public void opensTheErrorDemonstration() {
        recordsBeforeFailure = database.customerRecords();
        window().open(Screen.ERROR.address());
        theErrorPageIsShown();
    }

    @When("the visitor chooses the way back to the home page")
    public void choosesTheWayBack() {
        window().follow("Home");
    }

    @When("the clinic user opens the Edit Pet address of {string} under the owner {string}")
    public void opensTheEditPetAddressUnderAnotherOwner(String pet, String owner) {
        window().open(Screen.EDIT_PET.address(database.ownerId(owner), database.petId(pet)));
    }

    @Given("the database is not available")
    public void theDatabaseIsNotAvailable() {
        database.setAvailable(false);
    }

    @Then("the error page is shown")
    public void theErrorPageIsShown() {
        assertThat(window().view()).isInstanceOf(ErrorView.class);
        assertThat(window().text()).isNotBlank();
    }

    private String shownMessage() {
        return window().all(Paragraph.class).getFirst().getText();
    }

    @Then("the error page is shown with the message {string}")
    public void theErrorPageIsShownWithTheMessage(String message) {
        theErrorPageIsShown();
        assertThat(shownMessage()).isEqualTo(message);
    }

    @Then("the message {string} is shown")
    public void theMessageIsShown(String message) {
        assertThat(window().text()).contains(message);
    }

    @Then("the record of {string} can still be opened and is unchanged")
    public void theRecordCanStillBeOpened(String owner) {
        window().open(Screen.OWNER_RECORD.address(database.ownerId(owner)));
        assertThat(window().details()).containsEntry("Name", owner);
        assertThat(database.customerRecords()).isEqualTo(recordsBeforeFailure);
    }

    @Then("no details of {string} are shown")
    public void noDetailsAreShown(String pet) {
        assertThat(window().text()).doesNotContain(pet);
        assertThat(window().fields()).isEmpty();
    }

    // Header and drawer

    @Then("^the header and the navigation drawer are shown around the (?:error page|message)$")
    public void theHeaderAndTheDrawerAreShown() {
        var frame = window().ui().find(MainLayout.class).single();
        assertThat(frame.getContent()).isSameAs(window().view());
        assertThat(window().ui().find(DrawerToggle.class).single().isVisible()).isTrue();
        assertThat(window().menu().isVisible()).isTrue();
        assertThat(window().menu().getItems()).isNotEmpty();
    }

    // Technical detail

    private ILoggingEvent loggedFailure() {
        return log.list.stream()
                .filter(event -> event.getLevel() == Level.ERROR && event.getThrowableProxy() != null)
                .findFirst()
                .orElseThrow(() -> new AssertionError("The log contains no failure"));
    }

    @Then("the message of the failure is shown")
    public void theMessageOfTheFailureIsShown() {
        assertThat(shownMessage()).isNotBlank().isEqualTo(loggedFailure().getThrowableProxy().getMessage());
    }

    @Then("the server log contains the failure with its stack trace")
    public void theServerLogContainsTheFailure() {
        assertThat(loggedFailure().getThrowableProxy().getStackTraceElementProxyArray())
                .extracting(line -> line.getStackTraceElement().getMethodName()).contains("beforeEnter");
    }

    /** Records everything that the server sends to a real browser, except for the static program files. */
    @Then("no stack trace, class name, or query is sent to the browser")
    public void noTechnicalDetailIsSentToTheBrowser() {
        var responses = new ArrayList<Response>();
        browser.page().onResponse(responses::add);
        browser.open(Screen.ERROR.address());
        browser.page().waitForLoadState(com.microsoft.playwright.options.LoadState.NETWORKIDLE);

        List<String> sent = responses.stream()
                .filter(response -> !response.url().matches(".*\\.(js|css|svg|woff2?|png|ico|webmanifest)(\\?.*)?$"))
                .filter(response -> response.ok() || response.status() >= 400)
                .map(Response::text)
                .toList();

        assertThat(sent).anyMatch(body -> body.contains(shownMessage()));
        assertThat(sent).allSatisfy(body -> assertThat(body)
                .doesNotContain("ErrorDemonstrationView", "UserMessageException", "java.lang", "\\tat ")
                .doesNotContainPattern("\\.java:\\d+")
                .doesNotContainPattern("(?i)select .+ from "));
    }
}
