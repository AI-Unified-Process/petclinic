package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerListEntry;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/** UC-004 Find Owners by Last Name. */
@Route(value = "owners/find", layout = MainLayout.class)
@PageTitle("Find Owners")
public class FindOwnersView extends VerticalLayout {

    private final OwnerRepository owners;
    private final TextField lastName = new TextField("Last name");
    private final Grid<OwnerListEntry> grid = new Grid<>();

    FindOwnersView(OwnerRepository owners) {
        this.owners = owners;

        lastName.setAutofocus(true);
        lastName.setManualValidation(true);

        var find = new Button("Find Owner", _ -> search());
        find.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        find.addClickShortcut(Key.ENTER);
        var add = new Button("Add Owner", _ -> UI.getCurrent().navigate(RegisterOwnerView.class));
        var search = new HorizontalLayout(FlexComponent.Alignment.BASELINE, lastName, find, add);
        search.setWrap(true);

        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.addComponentColumn(owner -> new RouterLink(owner.contact().fullName(), OwnerDetailsView.class,
                OwnerRoutes.of(owner.id()))).setHeader("Name");
        grid.addColumn(owner -> owner.contact().address()).setHeader("Address");
        grid.addColumn(owner -> owner.contact().city()).setHeader("City");
        grid.addColumn(owner -> owner.contact().telephone()).setHeader("Telephone");
        grid.addColumn(owner -> String.join(" ", owner.petNames())).setHeader("Pets");
        grid.setSizeFull();
        grid.setVisible(false);

        setSizeFull();
        add(new H2("Find Owners"), search, grid);
    }

    private void search() {
        var start = lastName.getValue().strip();
        // two rows are enough to tell none, one and several apart
        var firstMatches = owners.findByLastName(start, 0, 2);
        lastName.setErrorMessage("not found");
        lastName.setInvalid(firstMatches.isEmpty());
        grid.setVisible(firstMatches.size() > 1);
        switch (firstMatches.size()) {
            case 0 -> lastName.focus();
            case 1 -> OwnerRoutes.openDetails(firstMatches.getFirst().id());
            default -> grid.setItems(
                    query -> owners.findByLastName(start, query.getOffset(), query.getLimit()).stream(),
                    _ -> owners.countByLastName(start));
        }
    }
}
