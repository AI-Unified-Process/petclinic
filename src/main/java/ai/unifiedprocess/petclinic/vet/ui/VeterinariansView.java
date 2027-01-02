package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.vet.domain.VetRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-002 View Veterinarians. */
@Route(value = "vets", layout = MainLayout.class)
@PageTitle("Veterinarians")
public class VeterinariansView extends VerticalLayout implements BeforeEnterObserver {

    private final VetRepository vets;
    private final Grid<Vet> grid = new Grid<>();

    VeterinariansView(VetRepository vets) {
        this.vets = vets;

        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.addColumn(Vet::firstName).setHeader("First Name");
        grid.addColumn(Vet::lastName).setHeader("Last Name");
        grid.addColumn(VeterinariansView::specialties).setHeader("Specialties");
        grid.setSizeFull();

        setSizeFull();
        add(new H2("Veterinarians"), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // The grid reads its rows after the navigation, too late for the error view. Reading one row now makes an
        // unreadable directory fail the navigation instead of showing an empty list (A2).
        vets.findAll(0, 1);
        grid.setItems(query -> vets.findAll(query.getOffset(), query.getLimit()).stream(), _ -> vets.count());
    }

    private static String specialties(Vet vet) {
        return vet.specialties().isEmpty() ? "none" : String.join(", ", vet.specialties());
    }
}
