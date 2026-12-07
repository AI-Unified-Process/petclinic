package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.core.ui.MainLayout;
import ai.unifiedprocess.petclinic.core.ui.ViewDataUnavailableException;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.vet.domain.VetRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.ErrorHandlerUtil;
import java.util.stream.Stream;
import org.springframework.dao.DataAccessException;

/**
 * UC-002 View Veterinarians.
 *
 * Lists the clinic's veterinarians with their specialties in a lazily loaded
 * grid. A failure of the count or of the first fetch during navigation ends in
 * the application error view (A2); a failure of a later fetch replaces the
 * partially loaded grid with the error view (A3).
 */
// UC-002 BR-003: no access annotation and no security; reachable without login.
@Route(value = "vets", layout = MainLayout.class)
@PageTitle("Veterinarians")
public class ViewVeterinariansView extends VerticalLayout {

    private final transient VetRepository vetRepository;

    public ViewVeterinariansView(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
        setSizeFull();

        H2 heading = new H2("Veterinarians");
        heading.addClassNames("page-heading");

        Grid<Vet> grid = new Grid<>();
        grid.setSizeFull();
        grid.addColumn(Vet::firstName).setHeader("First Name").setKey("firstName");
        grid.addColumn(Vet::lastName).setHeader("Last Name").setKey("lastName");
        grid.addColumn(ViewVeterinariansView::specialties)
                .setHeader("Specialties").setKey("specialties");
        // UC-002 BR-001: rows fetched while scrolling, at most 50 per fetch.
        grid.setPageSize(VetRepository.MAX_FETCH_SIZE);
        grid.getDataCommunicator().setPagingEnabled(true);
        grid.setItems(query -> fetch(query.getOffset(), query.getLimit()), query -> count());

        add(heading, grid);
    }

    private static String specialties(Vet vet) {
        return vet.specialties().isEmpty() ? "none" : String.join(", ", vet.specialties());
    }

    private Stream<Vet> fetch(int offset, int limit) {
        try {
            return vetRepository.findPage(offset, limit);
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

    // UC-002 A2/A3: the grid fetches after navigation, where the router no longer
    // turns a failure into an error view, so the view redirects to it itself.
    private static void showErrorView(DataAccessException e) {
        ErrorHandlerUtil.handleErrorByRedirectingToErrorView(new ViewDataUnavailableException(e));
    }
}
