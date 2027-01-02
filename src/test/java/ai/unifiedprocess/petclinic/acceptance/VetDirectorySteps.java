package ai.unifiedprocess.petclinic.acceptance;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class VetDirectorySteps {

    private final Database database;
    private final Desk desk;

    public VetDirectorySteps(Database database, Desk desk) {
        this.database = database;
        this.desk = desk;
    }

    private Window window() {
        return desk.window();
    }

    @Given("the clinic has only these veterinarians:")
    public void theClinicHasOnlyTheseVeterinarians(DataTable vets) {
        database.deleteVets();
        vets.asMaps().forEach(vet -> {
            var vetId = database.insertVet(vet.get("First Name"), vet.get("Last Name"));
            if (vet.get("Specialties") != null) {
                List.of(vet.get("Specialties").split(", "))
                        .forEach(specialty -> database.insertVetSpecialty(vetId, specialty));
            }
        });
    }

    @When("a visitor opens the vet directory")
    public void opensTheVetDirectory() {
        window().open(Screen.VETERINARIANS.address());
    }

    @Then("the directory contains the veterinarian {string} with the specialty {string}")
    public void theDirectoryContains(String vet, String specialty) {
        assertThat(window().row(vet)).containsEntry("Specialties", specialty);
    }

    @Then("the directory contains {int} veterinarians")
    public void theDirectoryContains(int count) {
        assertThat(window().rows()).hasSize(count);
    }

    @Then("the veterinarians are listed in this order:")
    public void theVeterinariansAreListedInThisOrder(List<String> vets) {
        assertThat(window().column("Name")).isEqualTo(vets);
    }

    @Then("the specialties of {string} are listed in this order:")
    public void theSpecialtiesAreListedInThisOrder(String vet, List<String> specialties) {
        assertThat(window().row(vet).get("Specialties").split(", ")).containsExactlyElementsOf(specialties);
    }

    @Then("the specialties of {string} are shown as {string}")
    public void theSpecialtiesAreShownAs(String vet, String text) {
        assertThat(window().row(vet)).containsEntry("Specialties", text);
    }

    @Then("the directory has the columns {string} and {string}")
    public void theDirectoryHasTheColumns(String first, String second) {
        assertThat(window().columns()).containsExactly(first, second);
    }

    @Then("there is no action to add, change, or remove a veterinarian or a specialty")
    public void thereIsNoActionToChangeTheDirectory() {
        assertThat(window().view()).isInstanceOf(Screen.VETERINARIANS.view());
        assertThat(window().rows()).isNotEmpty();
        assertThat(window().actions()).isEmpty();
        assertThat(window().fields()).isEmpty();
    }
}
