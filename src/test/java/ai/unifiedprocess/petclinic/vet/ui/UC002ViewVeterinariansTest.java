package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.PetClinicTestBase;
import ai.unifiedprocess.petclinic.UseCase;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.welcome.ui.ViewWelcomePageView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.contextmenu.GridContextMenu;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.router.RouterLink;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-002: View Veterinarians.
 *
 * <p>The tests run in the rolled-back transaction of {@link PetClinicTestBase}, so the
 * vets a test adds (BR-001, BR-004), the rows A1 deletes, and the table A2 renames
 * never leave the test; A3 runs outside it and cleans up after itself.
 */
class UC002ViewVeterinariansTest extends PetClinicTestBase {

    private static final String GENERIC_MESSAGE =
            "An unexpected error occurred. Please try again later.";

    /** Asks the backend for far more rows than BR-001 allows in a single fetch. */
    private static final int LARGE_LIMIT = 1000;

    /** The seed vets in BR-004 order: first name, last name, specialties (BR-002). */
    private static final List<List<String>> SEED_VETS = List.of(
            List.of("James", "Carter", "none"),
            List.of("Linda", "Douglas", "dentistry, surgery"),
            List.of("Sharon", "Jenkins", "none"),
            List.of("Helen", "Leary", "radiology"),
            List.of("Rafael", "Ortega", "surgery"),
            List.of("Henry", "Stevens", "radiology"));

    /** Vets the BR-001 tests add on top of the six seed vets. */
    private static final int ADDED_VETS = 120;

    @Autowired
    private JdbcClient jdbcClient;

    // ---- Main Success Scenario ---------------------------------------------

    @Test
    @UseCase(id = "UC-002", businessRules = {"BR-002", "BR-004"}, requirements = "NFR-003")
    void veterinariansLinkShowsAllVetsSortedWithSpecialties() {
        navigate(ViewWelcomePageView.class);

        // Step 1: the "Veterinarians" link in the navigation bar.
        test(find(SideNav.class).single()).clickItem("Veterinarians");

        assertEquals("vets", UI.getCurrent().getInternals().getActiveViewLocation().getPath());
        Grid<Vet> grid = vetsGrid();
        assertEquals("First Name", test(grid).getHeaderCell(0));
        assertEquals("Last Name", test(grid).getHeaderCell(1));
        assertEquals("Specialties", test(grid).getHeaderCell(2));
        assertEquals(SEED_VETS, rows(grid));
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-002", requirements = "NFR-003")
    void specialtiesAreListedAlphabeticallyAndNoneWhenAbsent() {
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // Linda Douglas holds surgery and dentistry: alphabetically "dentistry, surgery".
        assertEquals("dentistry, surgery", test(grid).getCellText(1, 2));
        // James Carter holds no specialty.
        assertEquals("none", test(grid).getCellText(0, 2));
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-004", requirements = "NFR-003")
    void vetsWithSameNameAreOrderedByIdentifier() {
        // Inserted in descending id order, so insertion order cannot pass for id order.
        insertVet(9002, "Anna", "Carter");
        insertVet(9001, "Anna", "Carter");
        insertVet(9000, "Zoe", "Carter");

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // Same last name: by first name; same last and first name: by id ascending.
        assertEquals(List.of("Anna", "Carter"), List.of(test(grid).getCellText(0, 0), test(grid).getCellText(0, 1)));
        assertEquals(9001, test(grid).getRow(0).id());
        assertEquals(9002, test(grid).getRow(1).id());
        assertEquals(List.of("James", "Carter"), List.of(test(grid).getCellText(2, 0), test(grid).getCellText(2, 1)));
        assertEquals(List.of("Zoe", "Carter"), List.of(test(grid).getCellText(3, 0), test(grid).getCellText(3, 1)));
        assertEquals("Douglas", test(grid).getCellText(4, 1));
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001", requirements = {"NFR-001", "NFR-002"})
    void noMoreThanFiftyVetsFirstFetchReturnsAll() {
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // Six vets (≤ 50): the first fetch returns all of them, nothing remains for step 4.
        List<Vet> firstFetch = fetch(grid, 0);
        assertEquals(List.of("Carter", "Douglas", "Jenkins", "Leary", "Ortega", "Stevens"),
                firstFetch.stream().map(Vet::lastName).toList());
        assertEquals(6, test(grid).size());
    }

    @Test
    @UseCase(id = "UC-002", businessRules = {"BR-001", "BR-004"}, requirements = {"NFR-001", "NFR-002"})
    void everyFetchReturnsAtMostFiftyVetsUntilAllAreLoaded() {
        insertAddedVets();
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // 126 vets: no page controls, the grid knows all rows and loads them while scrolling.
        assertEquals(126, test(grid).size());

        // First fetch (step 2): at most 50, the first 50 in BR-004 order.
        List<Vet> first = fetch(grid, 0);
        assertEquals(50, first.size());
        assertEquals("Carter", first.get(0).lastName());
        assertEquals("Vet044", first.get(49).lastName());

        // Fetches while scrolling (step 4): at most 50 each, appending the next chunk.
        List<Vet> second = fetch(grid, 50);
        assertEquals(50, second.size());
        assertEquals("Vet045", second.get(0).lastName());
        assertEquals("Vet094", second.get(49).lastName());

        List<Vet> third = fetch(grid, 100);
        assertEquals(26, third.size());
        assertEquals("Vet095", third.get(0).lastName());
        assertEquals("Vet120", third.get(25).lastName());

        // Scrolling to the end shows the last vet.
        assertEquals("Vet120", test(grid).getCellText(125, 1));
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001", requirements = "NFR-001")
    void gridHasNoPageControls() {
        insertAddedVets();
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // 126 vets, more than one fetch holds: still no control to page through them.
        assertEquals(126, test(grid).size());
        assertEquals(List.of(), controlsInView(),
                "Expected no page controls (buttons, links, page number or page size fields)");
        assertTrue(grid.getFooterRows().isEmpty(), "Expected no paging footer");
    }

    @Test
    @UseCase(id = "UC-002", requirements = "C-011")
    void viewOffersNoMaintenanceOfVetsOrSpecialties() {
        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();

        // No add, edit or delete control for vets or specialties.
        assertEquals(List.of(), controlsInView(), "Expected no add, edit or delete controls");
        assertTrue(findInView(GridContextMenu.class).all().isEmpty(), "Expected no row context menu");
        assertEquals(null, grid.getEditor().getBinder(), "Expected no inline editor");

        // Clicking or double-clicking a vet opens no form and leaves the view.
        test(grid).clickRow(1);
        test(grid).doubleClickRow(1);
        assertTrue(find(Dialog.class).all().isEmpty(), "Expected no edit dialog");
        assertEquals("vets", UI.getCurrent().getInternals().getActiveViewLocation().getPath());
        assertEquals(List.of(), controlsInView(), "Expected no edit controls after selecting a vet");
    }

    @Test
    @UseCase(id = "UC-002")
    void loadingAndScrollingModifiesNoData() {
        insertAddedVets();
        Map<String, List<Map<String, Object>>> before = vetData();

        navigate(ViewVeterinariansView.class);
        Grid<Vet> grid = vetsGrid();
        // Step 4: scroll to the end, which loads every chunk.
        grid.getDataCommunicator().setViewportRange(50, 50);
        roundTrip();
        grid.getDataCommunicator().setViewportRange(100, 26);
        roundTrip();
        assertEquals("Vet120", test(grid).getCellText(125, 1));

        // Success postcondition: no data is modified.
        assertEquals(before, vetData());
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-003", requirements = "C-010")
    void veterinariansViewIsReachableWithoutLogin() {
        // No authentication is performed (UC-001 BR-001).
        assertDoesNotThrow(() -> navigate(ViewVeterinariansView.class),
                "Expected 'vets' to open without login");
        assertDoesNotThrow(() -> find(H2.class).withText("Veterinarians").single(),
                "Expected the Veterinarians heading");
    }

    // ---- A1: No Veterinarians Registered -------------------------------------

    @Test
    @UseCase(id = "UC-002", scenario = "A1: No Veterinarians Registered")
    void noVetsRendersEmptyGrid() {
        jdbcClient.sql("DELETE FROM vet_specialties").update();
        jdbcClient.sql("DELETE FROM vets").update();

        navigate(ViewVeterinariansView.class);

        Grid<Vet> grid = vetsGrid();
        assertEquals(0, test(grid).size());
        assertTrue(find(Paragraph.class).withText(GENERIC_MESSAGE).all().isEmpty(),
                "An empty clinic is not an error");
    }

    // ---- A2: Veterinarians Cannot Be Retrieved -------------------------------

    @Test
    @UseCase(id = "UC-002", scenario = "A2: Veterinarians Cannot Be Retrieved")
    void failingFirstRetrievalShowsErrorViewInsteadOfGrid() {
        makeVetsUnreadable();

        UI.getCurrent().navigate("vets");
        roundTrip();

        assertErrorViewInsteadOfGrid();
    }

    // ---- A3: Further Veterinarians Cannot Be Retrieved -----------------------

    /**
     * Runs outside the test transaction, as the view does in production: each repository
     * call has its own transaction, so the failed fetch does not abort the next query
     * (PostgreSQL would reject every later statement of a shared transaction). What it
     * changes is undone in {@code finally}.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @UseCase(id = "UC-002", scenario = "A3: Further Veterinarians Cannot Be Retrieved")
    void failingFetchWhileScrollingReplacesGridWithErrorView() {
        try {
            insertAddedVets();
            navigate(ViewVeterinariansView.class);
            Grid<Vet> grid = vetsGrid();
            assertEquals("Carter", test(grid).getCellText(0, 1));

            makeVetsUnreadable();
            // Scroll toward the end: the client asks for rows 100-125, which are not loaded yet.
            grid.getDataCommunicator().setViewportRange(100, 26);
            roundTrip();

            assertErrorViewInsteadOfGrid();
        } finally {
            jdbcClient.sql("ALTER TABLE IF EXISTS vets_unavailable RENAME TO vets").update();
            jdbcClient.sql("DELETE FROM vets WHERE first_name = 'Test' AND last_name LIKE 'Vet___'").update();
        }
    }

    // ---- helpers -------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private Grid<Vet> vetsGrid() {
        return find(Grid.class).single();
    }

    /** Every control in the view that could page, add, edit or delete. */
    private List<Component> controlsInView() {
        return Stream.of(Button.class, Anchor.class, RouterLink.class, Select.class, ComboBox.class,
                        IntegerField.class, NumberField.class, TextField.class, Checkbox.class,
                        Upload.class, MenuBar.class)
                .<Component>flatMap(type -> findInView(type).all().stream())
                .toList();
    }

    /** The full content of the tables UC-002 reads, in a stable order. */
    private Map<String, List<Map<String, Object>>> vetData() {
        return Map.of(
                "vets", jdbcClient.sql("SELECT * FROM vets ORDER BY id").query().listOfRows(),
                "specialties", jdbcClient.sql("SELECT * FROM specialties ORDER BY id").query().listOfRows(),
                "vet_specialties", jdbcClient.sql(
                        "SELECT * FROM vet_specialties ORDER BY vet_id, specialty_id").query().listOfRows());
    }

    private List<List<String>> rows(Grid<Vet> grid) {
        return IntStream.range(0, test(grid).size())
                .mapToObj(row -> List.of(test(grid).getCellText(row, 0),
                        test(grid).getCellText(row, 1), test(grid).getCellText(row, 2)))
                .toList();
    }

    /** One backend fetch of the grid, asking for more rows than BR-001 allows. */
    private static List<Vet> fetch(Grid<Vet> grid, int offset) {
        @SuppressWarnings("unchecked")
        DataProvider<Vet, Object> provider = (DataProvider<Vet, Object>) grid.getDataProvider();
        return provider.fetch(new Query<>(offset, LARGE_LIMIT, List.of(), null, null)).toList();
    }

    private void insertVet(int id, String firstName, String lastName) {
        jdbcClient.sql("INSERT INTO vets (id, first_name, last_name) VALUES (:id, :first, :last)")
                .param("id", id).param("first", firstName).param("last", lastName)
                .update();
    }

    /** Vet001 … Vet120, all sorting after the seed vets' last names. */
    private void insertAddedVets() {
        jdbcClient.sql("""
                INSERT INTO vets (first_name, last_name)
                SELECT 'Test', 'Vet' || lpad(n::text, 3, '0') FROM generate_series(1, :count) AS n
                """).param("count", ADDED_VETS).update();
    }

    /** The vets can no longer be read; the test transaction's rollback restores the table. */
    private void makeVetsUnreadable() {
        jdbcClient.sql("ALTER TABLE vets RENAME TO vets_unavailable").update();
    }

    private void assertErrorViewInsteadOfGrid() {
        assertTrue(find(Grid.class).all().isEmpty(),
                "No partial or empty list may be presented as the clinic's veterinarians");
        assertDoesNotThrow(() -> find(H2.class).withText("Something happened...").single(),
                "Expected the application error view");
        // UC-010 BR-003: exactly the generic message, no technical details.
        Paragraph message = find(Paragraph.class).single();
        assertThat(message.getText()).isEqualTo(GENERIC_MESSAGE);
        // UC-010 BR-002: inside the application shell.
        assertDoesNotThrow(() -> find(SideNavItem.class)
                        .withPropertyValue(SideNavItem::getLabel, "Veterinarians").single(),
                "Expected the navigation shell around the error view");
    }
}
