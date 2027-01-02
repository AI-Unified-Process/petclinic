package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.ContactDetails;
import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;

/** UC-005 View Owner Details */
@Route("owners/:ownerId([0-9]+)")
@PageTitle("Owner Details | AIUP PetClinic")
public class OwnerDetailsView extends VerticalLayout implements BeforeEnterObserver {

    private final RequestedRecords requested;
    private final PetRepository pets;

    OwnerDetailsView(RequestedRecords requested, PetRepository pets) {
        this.requested = requested;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Owner owner = requested.owner(event);
        ContactDetails contact = owner.contact();

        removeAll();
        add(new H1("Owner Details"),
                new DetailsList()
                        .entry("Name", contact.name())
                        .entry("Address", contact.address())
                        .entry("City", contact.city())
                        .entry("Telephone", contact.telephone()),
                new HorizontalLayout(
                        action("Edit Owner", EditOwnerView.class, RequestedRecords.parameters(owner.id())),
                        action("Add New Pet", NewPetView.class, RequestedRecords.parameters(owner.id()))),
                new H2("Pets and Visits"));
        for (Pet pet : pets.findByOwner(owner.id())) {
            add(new PetPanel(pet, RequestedRecords.parameters(owner.id(), pet.id())));
        }
    }

    private static Button action(String caption, Class<? extends Component> target, RouteParameters parameters) {
        return new Button(caption, event ->
                event.getSource().getUI().ifPresent(ui -> ui.navigate(target, parameters)));
    }

    /** One pet with its visits and actions. */
    static class PetPanel extends VerticalLayout {

        PetPanel(Pet pet, RouteParameters parameters) {
            addClassName("pet-panel");
            setPadding(false);
            add(new DetailsList()
                    .entry("Name", pet.details().name())
                    .entry("Birth Date", pet.details().birthDate().toString())
                    .entry("Type", pet.details().type().name()));
            add(pet.visits().isEmpty() ? new Paragraph("(no visits yet)") : new VisitGrid(pet.visits()));
            add(new HorizontalLayout(
                    action("Edit Pet", EditPetView.class, parameters),
                    action("Add Visit", NewVisitView.class, parameters)));
        }
    }
}
