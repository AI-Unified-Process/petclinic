package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.OwnerWithPetNames;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/** The search result: a list of owners, or the record itself when only one owner matches. */
@Route(value = "owners", layout = MainLayout.class)
@PageTitle("Owners")
public class OwnersView extends VerticalLayout implements BeforeEnterObserver {

    static final String LAST_NAME = "lastName";

    private final OwnerRepository owners;
    private final Grid<OwnerWithPetNames> grid = new Grid<>();

    public OwnersView(OwnerRepository owners) {
        this.owners = owners;

        grid.addComponentColumn(row -> new RouterLink(
                row.owner().fullName(), OwnerView.class, RecordParameters.of(row.owner().id()))).setHeader("Name");
        grid.addColumn(row -> row.owner().address()).setHeader("Address");
        grid.addColumn(row -> row.owner().city()).setHeader("City");
        grid.addColumn(row -> row.owner().telephone()).setHeader("Telephone");
        grid.addColumn(row -> String.join(", ", row.petNames())).setHeader("Pets");
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        setSizeFull();
        add(new H1("Owners"));
        addAndExpand(grid);
    }

    static QueryParameters search(String lastName) {
        return QueryParameters.of(LAST_NAME, lastName);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var term = event.getLocation().getQueryParameters().getSingleParameter(LAST_NAME).orElse("");
        var beginning = term.strip();

        switch (owners.countByLastName(beginning)) {
            case 0 -> event.forwardTo(FindOwnersView.class, search(term));
            case 1 -> {
                var onlyMatch = owners.findByLastName(beginning, 0, 1).getFirst().owner();
                event.forwardTo(OwnerView.class, RecordParameters.of(onlyMatch.id()), QueryParameters.empty());
            }
            default -> grid.setItems(
                    query -> owners.findByLastName(beginning, query.getOffset(), query.getLimit()).stream(),
                    query -> owners.countByLastName(beginning));
        }
    }
}
