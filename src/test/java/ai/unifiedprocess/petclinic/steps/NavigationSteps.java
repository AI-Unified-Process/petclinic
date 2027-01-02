package ai.unifiedprocess.petclinic.steps;

import static org.assertj.core.api.Assertions.assertThat;

import ai.unifiedprocess.petclinic.owner.ui.AddPetView;
import ai.unifiedprocess.petclinic.owner.ui.BookVisitView;
import ai.unifiedprocess.petclinic.owner.ui.FindOwnersView;
import ai.unifiedprocess.petclinic.owner.ui.OwnerDetailsView;
import ai.unifiedprocess.petclinic.owner.ui.UpdateOwnerView;
import ai.unifiedprocess.petclinic.owner.ui.UpdatePetView;
import ai.unifiedprocess.petclinic.support.Browser;
import ai.unifiedprocess.petclinic.support.ClinicData;
import ai.unifiedprocess.petclinic.system.ui.FailureView;
import ai.unifiedprocess.petclinic.system.ui.PageNotFoundView;
import ai.unifiedprocess.petclinic.system.ui.WelcomeView;
import ai.unifiedprocess.petclinic.vet.ui.VeterinariansView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinRequest;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Getting from view to view, and the views without data of their own. */
public class NavigationSteps {

    private static final Map<String, Class<? extends Component>> VIEWS = Map.of(
            "UC-002", VeterinariansView.class,
            "UC-006", UpdateOwnerView.class,
            "UC-007", AddPetView.class,
            "UC-008", UpdatePetView.class,
            "UC-009", BookVisitView.class);

    private final Browser browser;
    private final ClinicData data;

    public NavigationSteps(Browser browser, ClinicData data) {
        this.browser = browser;
        this.data = data;
    }

    // --- opening views -----------------------------------------------------------------------------------------

    @When("the Visitor opens the address {string}")
    public void openAddress(String address) {
        browser.open(address);
    }

    @Given("^the (?:Visitor|Clinic User) is on the welcome page$")
    public void onWelcomePage() {
        browser.open("");
        assertThat(browser.view()).isInstanceOf(WelcomeView.class);
    }

    @Given("the Clinic User is on the Find Owners view")
    public void onFindOwners() {
        browser.open("");
        browser.followNavigation("Find Owners");
        findOwnersIsShown();
    }

    @When("the Visitor opens the veterinarians list")
    public void openVets() {
        browser.open("vets");
    }

    @When("the Clinic User opens the details of {string}")
    public void openDetails(String owner) {
        browser.open("owners/" + data.ownerId(owner));
    }

    @Given("the Clinic User is on the details of {string}")
    public void onDetails(String owner) {
        openDetails(owner);
        assertThat(browser.view()).isInstanceOf(OwnerDetailsView.class);
        assertThat(browser.facts()).containsEntry("Name", owner);
    }

    @When("the Clinic User opens the details of an owner that does not exist")
    public void openDetailsOfUnknownOwner() {
        browser.open("owners/" + data.unusedId("owners"));
    }

    @When("the Clinic User opens the edit form of an owner that does not exist")
    public void openEditFormOfUnknownOwner() {
        browser.open("owners/" + data.unusedId("owners") + "/edit");
    }

    @When("the Clinic User opens the pet form of an owner that does not exist")
    public void openPetFormOfUnknownOwner() {
        browser.open("owners/" + data.unusedId("owners") + "/pets/new");
    }

    @When("^the Clinic User opens the (edit|visit) form of the pet \"([^\"]*)\" under an owner that does not exist$")
    public void openFormUnderUnknownOwner(String form, String pet) {
        int petId = data.jdbc().queryForObject("SELECT id FROM pets WHERE name = ?", Integer.class, pet);
        openPetForm(data.unusedId("owners"), petId, form);
    }

    @When("^the Clinic User opens the (edit|visit) form of a pet that does not exist under \"([^\"]*)\"$")
    public void openFormOfUnknownPet(String form, String owner) {
        openPetForm(data.ownerId(owner), data.unusedId("pets"), form);
    }

    @When("^the Clinic User opens the (edit|visit) form of the pet \"([^\"]*)\" under the owner \"([^\"]*)\"$")
    public void openFormUnderOwner(String form, String pet, String owner) {
        int petId = data.jdbc().queryForObject("SELECT id FROM pets WHERE name = ?", Integer.class, pet);
        openPetForm(data.ownerId(owner), petId, form);
    }

    private void openPetForm(int ownerId, int petId, String form) {
        browser.open("owners/" + ownerId + "/pets/" + petId + (form.equals("edit") ? "/edit" : "/visits/new"));
    }

    // --- links and actions -------------------------------------------------------------------------------------

    @When("^the (?:Visitor|Clinic User) follows the navigation link \"([^\"]*)\"$")
    public void followNavigation(String label) {
        browser.followNavigation(label);
    }

    @When("^the Visitor follows the link \"([^\"]*)\"$")
    public void followLink(String text) {
        browser.choose(text);
    }

    @When("the Clinic User chooses {string}")
    public void choose(String action) {
        browser.choose(action);
    }

    @When("the Clinic User chooses {string} next to the pet {string}")
    public void chooseForPet(String action, String pet) {
        browser.chooseForPet(action, pet);
    }

    // --- what is shown -----------------------------------------------------------------------------------------

    @Given("nobody is logged in")
    public void nobodyIsLoggedIn() {
        browser.view();
        assertThat(VaadinRequest.getCurrent().getUserPrincipal()).isNull();
    }

    @Then("the welcome page is shown with the clinic logo and a decorative image")
    public void welcomePage() {
        assertThat(browser.view()).isInstanceOf(WelcomeView.class);
        var images = browser.all(Image.class);
        assertThat(images).extracting(image -> image.getAlt().orElse("")).containsExactly("AIUP PetClinic logo", "");
        assertThat(images).allSatisfy(image ->
                assertThat(getClass().getResource("/META-INF/resources/" + image.getSrc())).isNotNull());
    }

    @Then("^the navigation offers (\".*\")$")
    public void navigationOffers(String labels) {
        assertThat(browser.navigationLabels()).containsExactlyElementsOf(quoted(labels));
    }

    @Then("the Find Owners view is shown")
    public void findOwnersIsShown() {
        assertThat(browser.view()).isInstanceOf(FindOwnersView.class);
    }

    @Then("^the view of (UC-\\d+) is shown$")
    public void viewOfUseCase(String useCase) {
        assertThat(browser.view()).isInstanceOf(VIEWS.get(useCase));
    }

    @Then("the view offers no action and no input field")
    public void readOnly() {
        assertThat(browser.view()).isInstanceOf(VeterinariansView.class);
        assertThat(browser.actions()).isEmpty();
        assertThat(browser.fields()).isEmpty();
    }

    @Then("^the notification \"(.*)\" is shown$")
    public void notification(String text) {
        assertThat(browser.notifications()).contains(text);
    }

    // --- error view --------------------------------------------------------------------------------------------

    @Then("the application error view is shown with the heading {string}")
    public void errorHeading(String heading) {
        assertErrorView();
        assertThat(browser.all(H2.class)).extracting(H2::getText).containsExactly(heading);
    }

    @Then("the application error view shows the message {string}")
    public void errorMessage(String message) {
        assertErrorView();
        assertThat(message()).isEqualTo(message);
    }

    @Then("the application error view shows nothing but the heading, the message and the link {string}")
    public void nothingElse(String link) {
        assertErrorView();
        var parts = ((VerticalLayout) browser.view()).getChildren().toList();
        assertThat(parts).<Class<?>>extracting(Component::getClass)
                .containsExactly(H2.class, Paragraph.class, RouterLink.class);
        assertThat(((RouterLink) parts.getLast()).getText()).isEqualTo(link);
        assertThat(Browser.text(browser.view()))
                .isEqualTo(browser.all(H2.class).getFirst().getText() + message() + link);
    }

    @Then("^the message contains none of (\".*\")$")
    public void messageWithout(String words) {
        assertThat(message()).isNotBlank().doesNotContainIgnoringCase(quoted(words).toArray(String[]::new));
    }

    private void assertErrorView() {
        assertThat(browser.view()).isInstanceOfAny(FailureView.class, PageNotFoundView.class);
    }

    private String message() {
        return browser.all(Paragraph.class).getFirst().getText();
    }

    static List<String> quoted(String list) {
        return Stream.of(list.split(", ")).map(item -> item.substring(1, item.length() - 1)).toList();
    }
}
