package ai.unifiedprocess.petclinic.vet.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.unifiedprocess.petclinic.PetClinicTestBase;
import ai.unifiedprocess.petclinic.UseCase;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.welcome.ui.ViewWelcomePageView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.contextmenu.GridContextMenu;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.data.provider.Query;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-002: View Veterinarians.
 *
 * <p>Runs against the seed data of {@code V2__seed_reference_data.sql} (six vets). Every test runs in
 * the rolled-back transaction of {@link PetClinicTestBase}; a test that needs more vets, an empty
 * clinic, or a failing read arranges it inside that transaction, so the shared seed data is never
 * changed for good.
 */
class UC002ViewVeterinariansTest extends PetClinicTestBase {

    private static final String GENERIC_MESSAGE =
            "An unexpected error occurred. Please try again later.";

    /** Most veterinarians a single fetch may return (BR-001). */
    private static final int MAX_FETCH = 50;

    @Autowired
    private JdbcClient jdbcClient;

    // ---- Main success scenario ---------------------------------------------

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-003", requirements = "C-010")
    void veterinariansLinkInNavigationOpensTheGridWithoutLogin() {
        // Step 1: the Visitor (not logged in, BR-003) clicks "Veterinarians" in the navigation bar.
        navigate(ViewWelcomePageView.class);
        SideNavItem link = find(SideNavItem.class)
                .withPropertyValue(SideNavItem::getLabel, "Veterinarians").single();

        UI.getCurrent().navigate(link.getPath());

        assertThat(UI.getCurrent().getInternals().getActiveViewLocation().getPath()).isEqualTo("vets");
        assertDoesNotThrow(() -> find(Grid.class).single(), "Expected the veterinarians grid");
    }

    @Test
    @UseCase(id = "UC-002", businessRules = {"BR-002", "BR-004"}, requirements = "NFR-003")
    void gridShowsEveryVetWithNamesAndSpecialtiesSortedByName() {
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        assertThat(test(grid).getHeaderCell(0)).isEqualTo("First Name");
        assertThat(test(grid).getHeaderCell(1)).isEqualTo("Last Name");
        assertThat(test(grid).getHeaderCell(2)).isEqualTo("Specialties");

        // Step 2 + BR-004: by last name; step 3: names and comma-separated specialties or "none";
        // BR-002: Linda Douglas holds surgery and dentistry, listed alphabetically.
        assertThat(rows(grid)).containsExactly(
                List.of("James", "Carter", "none"),
                List.of("Linda", "Douglas", "dentistry, surgery"),
                List.of("Sharon", "Jenkins", "none"),
                List.of("Helen", "Leary", "radiology"),
                List.of("Rafael", "Ortega", "surgery"),
                List.of("Henry", "Stevens", "radiology"));
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-004", requirements = "NFR-003")
    void vetsWithSameLastNameAreSortedByFirstNameAndSameNamesById() {
        insertVet("Zoe", "Carter", "surgery");
        insertVet("Adam", "Carter", "radiology");
        // Two vets with the same last and first name: the one inserted first has the lower id.
        int lowerId = insertVet("Anna", "Abbott", "surgery");
        int higherId = insertVet("Anna", "Abbott", "dentistry");
        assertThat(lowerId).isLessThan(higherId);

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        assertThat(rows(grid).subList(0, 5)).containsExactly(
                List.of("Anna", "Abbott", "surgery"),
                List.of("Anna", "Abbott", "dentistry"),
                List.of("Adam", "Carter", "radiology"),
                List.of("James", "Carter", "none"),
                List.of("Zoe", "Carter", "surgery"));
        assertThat(test(grid).getRow(0).id()).isEqualTo(lowerId);
        assertThat(test(grid).getRow(1).id()).isEqualTo(higherId);
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001", requirements = {"NFR-001", "NFR-002"})
    void clinicWithFiftyVetsOrFewerIsLoadedByTheFirstFetch() {
        // 6 seed vets + 44 = exactly 50: the boundary at which step 4 does not occur.
        insertNumberedVets(MAX_FETCH - seedVetCount());

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        assertThat(firstFetch(grid, MAX_FETCH + 50)).hasSize(MAX_FETCH);
        assertThat(test(grid).size()).isEqualTo(MAX_FETCH);
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001", requirements = {"NFR-001", "NFR-002"})
    void gridsOwnFirstFetchLoadsAllFiftyVetsAndNoFurtherFetchOccurs() {
        // 6 seed vets + 44 = exactly 50.
        insertNumberedVets(MAX_FETCH - seedVetCount());

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // Step 2 + BR-001: the grid itself asks the backend for 50 vets per fetch, so the first
        // fetch of a clinic with 50 vets returns all of them.
        assertThat(grid.getPageSize()).isEqualTo(MAX_FETCH);
        grid.getDataCommunicator().setViewportRange(0, MAX_FETCH);
        roundTrip();

        // Step 4 does not occur: from here on every vet read must come from the first fetch. Any
        // further backend fetch would hit the unavailable table and replace the grid (A3).
        breakVetsTable();
        List<String> lastNames = new ArrayList<>();
        for (int i = 0; i < MAX_FETCH; i++) {
            lastNames.add(grid.getDataCommunicator().getItem(i).lastName());
        }
        roundTrip();

        assertThat(lastNames).hasSize(MAX_FETCH).startsWith("Carter")
                .endsWith("Zz" + pad(MAX_FETCH - 6));
        assertTrue(find(Paragraph.class).withText(GENERIC_MESSAGE).all().isEmpty(),
                "Expected no further fetch after the first one");
        assertDoesNotThrow(() -> find(Grid.class).withId("vets-grid").single(),
                "Expected the veterinarians grid to stay in place");
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001", requirements = {"NFR-001", "NFR-002"})
    void eachFetchReturnsAtMostFiftyVetsAndScrollingAppendsTheRest() {
        int total = 120;
        int added = total - seedVetCount();
        insertNumberedVets(added);

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // BR-001: no page controls; every fetch returns at most 50 vets, whatever is asked for.
        assertThat(grid.getPageSize()).isEqualTo(MAX_FETCH);
        assertThat(firstFetch(grid, total)).hasSize(MAX_FETCH);
        assertThat(fetch(grid, MAX_FETCH, total)).hasSize(MAX_FETCH);
        assertThat(fetch(grid, 2 * MAX_FETCH, total)).hasSize(total - 2 * MAX_FETCH);

        // Step 4: scrolling to the end appends the next chunks until all vets are loaded.
        assertThat(test(grid).size()).isEqualTo(total);
        assertThat(test(grid).getCellText(total - 1, 1)).isEqualTo("Zz" + pad(added));
        assertThat(test(grid).getCellText(0, 1)).isEqualTo("Carter");
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-004", requirements = "NFR-003")
    void orderStaysTheSameWhileScrolling() {
        // 60 vets with identical names: only the id decides their order across chunks.
        insertVets("Same", "Aaron", 60);

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            ids.add(test(grid).getRow(i).id());
        }
        assertThat(ids).isSorted().doesNotHaveDuplicates();
        assertThat(test(grid).getCellText(60, 1)).isEqualTo("Carter");
    }

    @Test
    @UseCase(id = "UC-002")
    void viewingTheVeterinariansModifiesNoData() {
        List<Map<String, Object>> vetsBefore = vetsTable();
        List<Map<String, Object>> specialtiesBefore = vetSpecialtiesTable();

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();
        for (int i = 0; i < test(grid).size(); i++) {
            test(grid).getRow(i);
        }

        assertThat(vetsTable()).isEqualTo(vetsBefore);
        assertThat(vetSpecialtiesTable()).isEqualTo(specialtiesBefore);
    }

    @Test
    @UseCase(id = "UC-002", requirements = "C-011")
    void veterinariansViewOffersNoControlsToMaintainVets() {
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();
        assertThat(test(grid).size()).isEqualTo(seedVetCount());

        // C-011: vets and specialties are maintained outside the application, so the view offers
        // no create, edit, or delete control.
        assertThat(findInView(Button.class).all()).as("buttons in the Veterinarians view").isEmpty();
        assertThat(findInView(Component.class).withCondition(HasValue.class::isInstance).all())
                .as("input fields in the Veterinarians view").isEmpty();
        assertThat(findInView(GridContextMenu.class).all()).as("context menus on the grid").isEmpty();
        assertThat(findInView(MenuBar.class).all()).as("menu bars in the Veterinarians view").isEmpty();
        assertThat(grid.getEditor().getBinder()).as("an inline editor on the grid").isNull();
    }

    // ---- Alternative flows ---------------------------------------------------

    @Test
    @UseCase(id = "UC-002", scenario = "A1: No Veterinarians Registered")
    void clinicWithoutVeterinariansShowsAnEmptyGrid() {
        jdbcClient.sql("DELETE FROM vet_specialties").update();
        jdbcClient.sql("DELETE FROM vets").update();

        navigate(ViewVeterinariansView.class);

        Grid<Vet> grid = vetsGrid();
        assertThat(test(grid).size()).isZero();
        assertTrue(find(Paragraph.class).withText(GENERIC_MESSAGE).all().isEmpty(),
                "An empty clinic is not an error");
    }

    @Test
    @UseCase(id = "UC-002", scenario = "A2: Veterinarians Cannot Be Retrieved")
    void failingFirstFetchShowsTheErrorViewInsteadOfTheGrid() {
        breakVetsTable();

        UI.getCurrent().navigate("vets");
        triggerFirstFetch();

        assertErrorViewInsideShellInsteadOfGrid();
    }

    /**
     * Runs outside the test transaction: a failed statement aborts a PostgreSQL transaction, so a
     * failure injected inside it would make every later read fail for that reason instead. The vets
     * this test adds and the renamed table are restored in {@code finally}.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @UseCase(id = "UC-002", scenario = "A3: Further Veterinarians Cannot Be Retrieved")
    void failingFetchWhileScrollingReplacesTheGridWithTheErrorView() {
        List<Integer> added = new ArrayList<>();
        try {
            int count = 120 - seedVetCount();
            for (int i = 1; i <= count; i++) {
                added.add(insertVet("Vet", "Zz" + pad(i), null));
            }
            navigate(ViewVeterinariansView.class);
            Grid<Vet> grid = vetsGrid();
            // Step 3: the first chunk is rendered.
            assertThat(test(grid).getCellText(0, 1)).isEqualTo("Carter");

            // Only the chunk query reads vet_specialties; the vets themselves stay countable.
            jdbcClient.sql("ALTER TABLE vet_specialties RENAME TO vet_specialties_unavailable").update();
            // Step 4: the Visitor scrolls past the first chunk, so the next chunk is fetched.
            // The client asks for the rows past the first chunk, as the grid does on scrolling.
            grid.getDataCommunicator().setViewportRange(MAX_FETCH, MAX_FETCH);
            roundTrip();

            assertErrorViewInsideShellInsteadOfGrid();
        } finally {
            jdbcClient.sql("ALTER TABLE IF EXISTS vet_specialties_unavailable RENAME TO vet_specialties")
                    .update();
            if (!added.isEmpty()) {
                jdbcClient.sql("DELETE FROM vets WHERE id IN (:ids)").param("ids", added).update();
            }
        }
    }

    // ---- Helpers ---------------------------------------------------------------

    private void assertErrorViewInsideShellInsteadOfGrid() {
        // Failure postcondition: no partial or empty list is presented.
        assertTrue(find(Grid.class).all().isEmpty(), "Expected the veterinarians grid to be replaced");
        // UC-010 BR-002: the error view is shown inside the application shell.
        assertDoesNotThrow(() -> find(SideNavItem.class)
                        .withPropertyValue(SideNavItem::getLabel, "Veterinarians").single(),
                "Expected the application shell's navigation around the error view");
        assertDoesNotThrow(() -> find(H2.class).withText("Something happened...").single(),
                "Expected the application error view");
        // UC-010 BR-003: the generic message and no technical details.
        List<Paragraph> paragraphs = find(Paragraph.class).all();
        assertEquals(List.of(GENERIC_MESSAGE), paragraphs.stream().map(Paragraph::getText).toList(),
                "Expected only the generic message on the error view");
    }

    @SuppressWarnings("unchecked")
    private Grid<Vet> vetsGrid() {
        return find(Grid.class).withId("vets-grid").single();
    }

    private void triggerFirstFetch() {
        find(Grid.class).all().forEach(grid -> {
            try {
                test(grid).size();
                test(grid).getRow(0);
            } catch (RuntimeException expectedWhenNoRows) {
                // nothing to show; the assertions check what the Visitor sees
            }
        });
    }

    private List<List<String>> rows(Grid<Vet> grid) {
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < test(grid).size(); i++) {
            rows.add(List.of(test(grid).getCellText(i, 0), test(grid).getCellText(i, 1),
                    test(grid).getCellText(i, 2)));
        }
        return rows;
    }

    /** The first fetch of step 2: offset 0, asking for {@code limit} vets. */
    private static List<Vet> firstFetch(Grid<Vet> grid, int limit) {
        return fetch(grid, 0, limit);
    }

    /** One fetch the grid's data provider makes from the backend. */
    private static List<Vet> fetch(Grid<Vet> grid, int offset, int limit) {
        return grid.getDataProvider()
                .fetch(new Query<>(offset, limit, List.of(), null, null))
                .toList();
    }

    /** Makes every read of the vets fail; the test transaction's rollback restores the table. */
    private void breakVetsTable() {
        jdbcClient.sql("ALTER TABLE vets RENAME TO vets_unavailable").update();
    }

    private int seedVetCount() {
        return jdbcClient.sql("SELECT count(*) FROM vets").query(Integer.class).single();
    }

    private void insertNumberedVets(int count) {
        // Last names "Zz001", "Zz002", … sort after every seed vet and among themselves by number.
        jdbcClient.sql("""
                INSERT INTO vets (first_name, last_name)
                SELECT 'Vet', 'Zz' || lpad(g::text, 3, '0') FROM generate_series(1, :count) g
                ORDER BY g
                """).param("count", count).update();
    }

    private void insertVets(String firstName, String lastName, int count) {
        for (int i = 0; i < count; i++) {
            insertVet(firstName, lastName, null);
        }
    }

    private int insertVet(String firstName, String lastName, String specialty) {
        int id = jdbcClient.sql("INSERT INTO vets (first_name, last_name) VALUES (:f, :l) RETURNING id")
                .param("f", firstName).param("l", lastName).query(Integer.class).single();
        if (specialty != null) {
            jdbcClient.sql("""
                    INSERT INTO vet_specialties (vet_id, specialty_id)
                    SELECT :id, id FROM specialties WHERE name = :name
                    """).param("id", id).param("name", specialty).update();
        }
        return id;
    }

    private static String pad(int number) {
        return String.format("%03d", number);
    }

    private List<Map<String, Object>> vetsTable() {
        return jdbcClient.sql("SELECT * FROM vets ORDER BY id").query().listOfRows();
    }

    private List<Map<String, Object>> vetSpecialtiesTable() {
        return jdbcClient.sql("SELECT * FROM vet_specialties ORDER BY vet_id, specialty_id")
                .query().listOfRows();
    }
}
