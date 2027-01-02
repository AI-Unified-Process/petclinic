package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.system.ui.Facts;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-005 View Owner Details. */
@Route(value = OwnerRoutes.OWNER, layout = MainLayout.class)
@PageTitle("Owner Details")
public class OwnerDetailsView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;

    OwnerDetailsView(OwnerRepository owners) {
        this.owners = owners;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        show(owners.get(OwnerRoutes.ownerId(event)));
    }

    private void show(Owner owner) {
        var parameters = OwnerRoutes.of(owner.id());
        removeAll();
        add(new H2("Owner Information"),
                new Facts()
                        .with("Name", owner.contact().fullName())
                        .with("Address", owner.contact().address())
                        .with("City", owner.contact().city())
                        .with("Telephone", owner.contact().telephone()),
                new HorizontalLayout(
                        new Button("Edit Owner", _ -> OwnerRoutes.open(UpdateOwnerView.class, parameters)),
                        new Button("Add New Pet", _ -> OwnerRoutes.open(AddPetView.class, parameters))),
                new H3("Pets and Visits"));
        owner.pets().forEach(pet -> add(new PetPanel(owner.id(), pet)));
    }
}
