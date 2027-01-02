package ai.unifiedprocess.petclinic.acceptance;

import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.sidenav.SideNavItem;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

/** Moving between the screens, and what all screens have in common. */
public class NavigationSteps {

    private final Database database;
    private final Desk desk;
    private final RealBrowser browser;

    public NavigationSteps(Database database, Desk desk, RealBrowser browser) {
        this.database = database;
        this.desk = desk;
        this.browser = browser;
    }

    private Window window() {
        return desk.window();
    }

    /** The address of a screen for the owner and the pet of the scenario, if it has any. */
    private String addressOf(Screen screen) {
        return withNumbers(screen.address());
    }

    private String withNumbers(String address) {
        if (address.contains("{owner}")) {
            address = address.replace("{owner}", String.valueOf(database.ownerId("George Franklin")));
        }
        if (address.contains("{pet}")) {
            address = address.replace("{pet}", String.valueOf(database.petId("Leo")));
        }
        return address;
    }

    @Given("^a visitor is on the (.+) screen$")
    public void isOnTheScreen(String name) {
        var screen = Screen.named(name);
        if (screen == Screen.OWNERS) {
            // With one owner alone the application opens the record and not the list
            database.insertOwner("Betty Davis");
        }
        window().open(addressOf(screen));
        theScreenIsShown(name);
    }

    @When("the visitor chooses {string} in the navigation menu")
    public void choosesInTheNavigationMenu(String entry) {
        window().chooseInMenu(entry);
    }

    @When("^the visitor uses the navigation menu to go to the (welcome page|owner search|vet directory)$")
    public void usesTheNavigationMenuToGoTo(String destination) {
        window().chooseInMenu(switch (destination) {
            case "welcome page" -> "Home";
            case "owner search" -> "Find Owners";
            default -> "Veterinarians";
        });
    }

    @When("a visitor opens the address {string} with the numbers of that owner and that pet")
    public void opensTheAddressWithTheNumbers(String address) {
        window().open(withNumbers(address));
    }

    @When("^(?:a visitor|the clinic user) opens the address \"(.*)\"$")
    public void opensTheAddress(String address) {
        window().open(address.contains("{George Franklin}")
                ? address.replace("{George Franklin}", String.valueOf(database.ownerId("George Franklin")))
                : address);
    }

    @Then("^the (Welcome|Find Owners|Owners|Veterinarians|Owner Record|Register Owner|Edit Owner|Add Pet|Edit Pet|Book Visit|Error) screen is shown$")
    public void theScreenIsShown(String name) {
        var screen = Screen.named(name);
        assertThat(window().view()).isInstanceOf(screen.view());
        assertThat(window().headings().getFirst()).isEqualTo(screen.heading());
    }

    @Then("^the (welcome page|owner search|vet directory) is shown$")
    public void theDestinationIsShown(String destination) {
        theScreenIsShown(switch (destination) {
            case "welcome page" -> "Welcome";
            case "owner search" -> "Find Owners";
            default -> "Veterinarians";
        });
    }

    @Then("the navigation menu leads to the welcome page, the owner search, and the vet directory")
    public void theNavigationMenuLeadsTo() {
        var address = window().address();
        for (var destination : List.of("welcome page", "owner search", "vet directory")) {
            window().open(address);
            usesTheNavigationMenuToGoTo(destination);
            theDestinationIsShown(destination);
        }
    }

    // Access and scope

    @When("^a person who has not identified themselves opens the (.+) screen$")
    public void anUnidentifiedPersonOpensTheScreen(String screen) {
        browser.open(addressOf(Screen.named(screen)));
    }

    @Then("^the (.+) screen is shown without a question for a user name or a password$")
    public void theScreenIsShownWithoutALogin(String name) {
        var screen = Screen.named(name);
        var page = browser.page();
        assertThat(page.locator("h1")).hasText(screen.heading());
        assertThat(page).hasURL(browser.url(addressOf(screen)));
        assertThat(page.locator("input[type=password]")).hasCount(0);
        assertThat(page.getByLabel("User")).hasCount(0);
    }

    @When("a visitor looks at the navigation menu")
    public void looksAtTheNavigationMenu() {
        window().open(Screen.WELCOME.address());
    }

    /** Opens every entry: the only input in reach of the menu is the search, the only actions are its buttons. */
    @Then("no entry leads to a screen that maintains veterinarians, specialties, or pet types")
    public void noEntryLeadsToAScreenForReferenceData() {
        var entries = window().menu().getItems().stream().map(SideNavItem::getLabel).toList();
        assertThat(entries).isNotEmpty();
        for (var entry : entries) {
            window().chooseInMenu(entry);
            assertThat(window().fields()).isSubsetOf("Last Name");
            assertThat(window().actions()).isSubsetOf("Find Owner", "Add Owner", "Home");
        }
    }

    // Layout

    @Then("the heading {string} is shown")
    public void theHeadingIsShown(String heading) {
        assertThat(window().headings()).contains(heading);
    }

    @Then("the headings {string} and {string} are shown")
    public void theHeadingsAreShown(String first, String second) {
        assertThat(window().headings()).containsExactly(first, second);
    }

    @Then("the heading {string} is shown above the earlier visits")
    public void theHeadingIsShownAboveTheEarlierVisits(String heading) {
        assertThat(window().headings()).endsWith(heading);
        var content = window().view().getChildren().toList();
        var visits = window().all(com.vaadin.flow.component.html.NativeTable.class).getFirst();
        assertThat(content.get(content.indexOf(visits) - 1).getElement().getText()).isEqualTo(heading);
    }

    @Then("the action {string} is offered")
    public void theActionIsOffered(String action) {
        assertThat(window().actions()).containsExactly(action);
    }

    @Then("the actions {string} and {string} are offered")
    public void theActionsAreOffered(String first, String second) {
        assertThat(window().actions()).containsOnlyOnce(first, second);
    }

    @Then("the link {string} is shown")
    public void theLinkIsShown(String link) {
        assertThat(window().all(com.vaadin.flow.router.RouterLink.class))
                .extracting(com.vaadin.flow.router.RouterLink::getText).containsExactly(link);
    }

    // Welcome page

    @When("a visitor opens the application without naming a screen")
    public void opensTheApplication() {
        window().open("/");
    }

    @When("a visitor opens the welcome page")
    public void opensTheWelcomePage() {
        window().open(Screen.WELCOME.address());
    }

    @Then("it shows the identity of the clinic")
    public void itShowsTheIdentityOfTheClinic() throws Exception {
        theClinicNameIsShown("PetClinic");
        aPictureOfPetsIsShown();
    }

    @Then("the clinic name {string} is shown")
    public void theClinicNameIsShown(String name) {
        var frame = window().ui().find(MainLayout.class).single();
        assertThat(Window.all(Span.class, frame)).extracting(Span::getText).contains(name);
    }

    /** That the picture shows pets is told by its text alternative. That it exists is checked over HTTP. */
    @Then("a picture of pets is shown")
    public void aPictureOfPetsIsShown() throws Exception {
        var picture = window().all(Image.class).getFirst();
        assertThat(picture.getAlt().orElseThrow()).contains("dog", "cat");
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(HttpRequest.newBuilder(URI.create(browser.url("/" + picture.getSrc()))).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Content-Type").orElseThrow()).startsWith("image/");
        }
    }
}
