package ai.unifiedprocess.petclinic.steps;

import static ai.unifiedprocess.petclinic.support.Values.list;
import static ai.unifiedprocess.petclinic.support.Values.pairs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ai.unifiedprocess.petclinic.support.Browser;
import ai.unifiedprocess.petclinic.support.ClinicData;
import com.vaadin.flow.component.select.Select;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.sql.SQLException;
import java.util.Map;

/** Filling in forms and reading them. */
public class FormSteps {

    private final Browser browser;
    private final ClinicData data;

    public FormSteps(Browser browser, ClinicData data) {
        this.browser = browser;
        this.data = data;
    }

    @When("the Clinic User enters:")
    public void enter(DataTable table) {
        pairs(table).forEach(browser::enter);
    }

    @When("the Clinic User enters a valid owner")
    public void enterValidOwner() {
        Map.of("First Name", "Jane", "Last Name", "Whitfield", "Address", "123 Oak St", "City", "Madison",
                "Telephone", "5551234567").forEach(browser::enter);
    }

    @When("^the Clinic User enters (\\d+) \\+ (\\d+) characters into \"([^\"]*)\"$")
    public void enterLongText(int max, int more, String field) {
        browser.enter(field, "x".repeat(max + more));
    }

    @When("the Clinic User enters {int} characters surrounded by spaces into {string}")
    public void enterSurroundedText(int length, String field) {
        browser.enter(field, "  " + "x".repeat(length) + "  ");
    }

    @When("the Clinic User submits the form")
    public void submit() {
        browser.submit();
    }

    @When("the Clinic User submits the form while another Clinic User records the pet {string} for {string}")
    public void submitAtTheSameMoment(String pet, String owner) throws SQLException {
        data.whileAnotherUserRecords(owner, pet, browser::submit);
    }

    @When("the Clinic User cancels")
    public void cancel() {
        browser.choose("Cancel");
    }

    @Then("the form shows:")
    public void formShows(DataTable table) {
        pairs(table).forEach((field, value) -> assertThat(browser.shown(field)).as(field).isEqualTo(value));
    }

    @Then("^the form has exactly the fields (\".*\")$")
    public void formFields(String labels) {
        assertThat(browser.fields().keySet()).containsExactlyElementsOf(NavigationSteps.quoted(labels));
    }

    @Then("the form names the owner {string}")
    public void formNamesOwner(String owner) {
        assertThat(browser.facts()).containsEntry("Owner", owner);
    }

    @Then("the form names the pet {string}")
    public void formNamesPet(String pet) {
        assertThat(browser.facts()).containsEntry("Pet", pet);
    }

    @Then("the field {string} is rejected")
    public void rejected(String field) {
        assertThat(browser.isRejected(field)).isTrue();
        assertThat(browser.error(field)).isNotBlank();
    }

    @Then("only the field {string} is rejected")
    public void onlyRejected(String field) {
        assertThat(browser.rejectedFields()).containsExactly(field);
        assertThat(browser.error(field)).isNotBlank();
    }

    @Then("the field {string} shows the error {string}")
    public void error(String field, String message) {
        assertThat(browser.error(field)).isEqualTo(message);
    }

    @Then("the field {string} shows no error")
    public void noError(String field) {
        assertThat(browser.isRejected(field)).isFalse();
    }

    @Then("the error of the field {string} states the maximum length {int}")
    public void maximumLength(String field, int max) {
        assertThat(browser.error(field)).containsPattern("\\b" + max + "\\b");
    }

    @Then("the field {string} still holds {int} characters")
    public void holds(String field, int length) {
        assertThat(browser.shown(field)).hasSize(length);
    }

    @Then("the field {string} offers exactly {string} in this order")
    public void offers(String field, String values) {
        assertThat(browser.offered(field)).containsExactlyElementsOf(list(values));
    }

    @Then("the field {string} accepts no value outside the configured pet types")
    public void onlyConfiguredTypes(String field) {
        assertThat(browser.offered(field)).containsExactlyInAnyOrderElementsOf(
                data.jdbc().queryForList("SELECT name FROM types", String.class));
        assertThatThrownBy(() -> browser.enter(field, "unicorn")).isInstanceOf(IllegalArgumentException.class);
        assertThat(browser.shown(field)).isEmpty();
    }

    @Then("the field {string} cannot be cleared")
    public void cannotBeCleared(String field) {
        assertThat(((Select<?>) browser.field(field)).isEmptySelectionAllowed()).isFalse();
        assertThat(browser.offered(field)).doesNotContain("").doesNotContainNull();
    }
}
