package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.vet.domain.VetRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-002 View Veterinarians */
@Route("vets")
@PageTitle("Veterinarians | AIUP PetClinic")
public class VeterinariansView extends VerticalLayout {

    VeterinariansView(VetRepository vets) {
        // asked before the grid exists, so an unreadable directory ends in the error view and not in an empty list (A2)
        vets.count();

        Grid<Vet> grid = new Grid<>();
        grid.addColumn(Vet::firstName).setHeader("First Name");
        grid.addColumn(Vet::lastName).setHeader("Last Name");
        grid.addColumn(vet -> vet.specialties().isEmpty() ? "none" : String.join(", ", vet.specialties()))
                .setHeader("Specialties");
        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.setItems(query -> vets.find(query.getOffset(), query.getLimit()).stream(), query -> vets.count());
        grid.setSizeFull();

        setSizeFull();
        add(new H1("Veterinarians"), grid);
    }
}
