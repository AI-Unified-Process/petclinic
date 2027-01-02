package ai.unifiedprocess.petclinic.vet.ui;

import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import ai.unifiedprocess.petclinic.vet.domain.Vet;
import ai.unifiedprocess.petclinic.vet.domain.VetRepository;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "vets", layout = MainLayout.class)
@PageTitle("Veterinarians")
public class VetsView extends VerticalLayout {

    public VetsView(VetRepository vets) {
        var grid = new Grid<Vet>();
        grid.addColumn(Vet::fullName).setHeader("Name");
        grid.addColumn(VetsView::specialtiesOf).setHeader("Specialties");
        grid.setItems(query -> vets.find(query.getOffset(), query.getLimit()).stream(), query -> vets.count());
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        setSizeFull();
        add(new H1("Veterinarians"));
        addAndExpand(grid);
    }

    private static String specialtiesOf(Vet vet) {
        return vet.specialties().isEmpty() ? "none" : String.join(", ", vet.specialties());
    }
}
