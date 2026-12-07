package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.core.ui.MainLayout;
import ai.unifiedprocess.petclinic.core.ui.ViewDataUnavailableException;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.vet.domain.VetRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.ErrorHandlerUtil;
import java.util.stream.Stream;
import org.springframework.dao.DataAccessException;

/**
 * UC-002 View Veterinarians.
 *
 * Lists the clinic's veterinarians with their specialties in a lazily loaded
 * grid. A failed fetch — the first one or one while scrolling — replaces the
 * grid with the application error view (A2, A3).
 */
// UC-002 BR-003: no access annotation and no security; reachable without login.
@Route(value = "vets", layout = MainLayout.class)
@PageTitle("Veterinarians")
public class ViewVeterinariansView extends VerticalLayout {

    static final String NO_SPECIALTIES = "none";

    private final transient VetRepository vetRepository;

    public ViewVeterinariansView(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
        setSizeFull();

        H2 heading = new H2("Veterinarians");
        heading.addClassNames("page-heading");

        Grid<Vet> grid = new Grid<>();
        grid.setId("vets-grid");
        grid.addColumn(Vet::firstName).setHeader("First Name").setKey("firstName");
        grid.addColumn(Vet::lastName).setHeader("Last Name").setKey("lastName");
        grid.addColumn(ViewVeterinariansView::specialties).setHeader("Specialties")
                .setKey("specialties");
        // UC-002 BR-001: lazy fetches of at most 50 vets, only while vets remain.
        grid.setPageSize(VetRepository.MAX_FETCH_SIZE);
        grid.setItems(this::fetch, query -> count());
        grid.setSizeFull();

        add(heading, grid);
    }

    private static String specialties(Vet vet) {
        return vet.specialties().isEmpty() ? NO_SPECIALTIES : String.join(", ", vet.specialties());
    }

    private Stream<Vet> fetch(Query<Vet, Void> query) {
        try {
            return vetRepository.findPage(query.getOffset(), query.getLimit());
        } catch (DataAccessException e) {
            showErrorView(e);
            return Stream.empty();
        }
    }

    private int count() {
        try {
            return vetRepository.count();
        } catch (DataAccessException e) {
            showErrorView(e);
            return 0;
        }
    }

    // A grid fetches after navigation has finished, so the router no longer turns the
    // failure into an error view: redirect to it explicitly (UC-002 A2, A3).
    private static void showErrorView(DataAccessException failure) {
        ViewDataUnavailableException wrapped = new ViewDataUnavailableException(failure);
        if (!ErrorHandlerUtil.handleErrorByRedirectingToErrorView(wrapped)) {
            throw wrapped;
        }
    }
}
