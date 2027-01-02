package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerListEntry;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-004 Find Owners by Last Name */
@Route("owners/find")
@PageTitle("Find Owners | AIUP PetClinic")
public class FindOwnersView extends VerticalLayout {

    private final OwnerRepository owners;
    private final TextField lastName = new TextField("Last name");
    private final Grid<OwnerListEntry> list = new Grid<>();

    FindOwnersView(OwnerRepository owners) {
        this.owners = owners;

        Button find = new Button("Find Owner", _ -> search());
        find.setId("submit");
        find.addThemeVariants(ButtonVariant.PRIMARY);
        Button add = new Button("Add Owner", event ->
                event.getSource().getUI().ifPresent(ui -> ui.navigate(NewOwnerView.class)));

        HorizontalLayout form = new HorizontalLayout(FlexComponent.Alignment.BASELINE, lastName, find, add);
        find.addClickShortcut(Key.ENTER).listenOn(lastName);

        list.addColumn(entry -> entry.owner().contact().name()).setHeader("Name");
        list.addColumn(entry -> entry.owner().contact().address()).setHeader("Address");
        list.addColumn(entry -> entry.owner().contact().city()).setHeader("City");
        list.addColumn(entry -> entry.owner().contact().telephone()).setHeader("Telephone");
        list.addColumn(entry -> String.join(" ", entry.petNames())).setHeader("Pets");
        list.asSingleSelect().addValueChangeListener(selection -> {
            if (selection.getValue() != null) {
                open(selection.getValue());
            }
        });
        list.setSizeFull();
        list.setVisible(false);

        setSizeFull();
        add(new H1("Find Owners"), form, list);
    }

    private void search() {
        String start = lastName.getValue().strip();
        int found = owners.countByLastName(start);

        lastName.setErrorMessage(found == 0 ? "not found" : null);
        lastName.setInvalid(found == 0);
        list.setVisible(found > 1);

        if (found == 1) {
            open(owners.findByLastName(start, 0, 1).getFirst());
        } else if (found > 1) {
            list.setItems(
                    query -> owners.findByLastName(start, query.getOffset(), query.getLimit()).stream(),
                    _ -> owners.countByLastName(start));
        }
    }

    private void open(OwnerListEntry entry) {
        getUI().ifPresent(ui ->
                ui.navigate(OwnerDetailsView.class, RequestedRecords.parameters(entry.owner().id())));
    }
}
