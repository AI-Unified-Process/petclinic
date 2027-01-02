package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetWithVisits;
import ai.unifiedprocess.petclinic.owner.domain.Visit;
import ai.unifiedprocess.petclinic.shared.ui.Confirmation;
import ai.unifiedprocess.petclinic.shared.ui.DetailList;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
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

import java.util.List;

/** The owner's record: contact details, pets, and visits, with every action that may follow. */
@Route(value = RecordParameters.OWNER_ROUTE, layout = MainLayout.class)
@PageTitle("Owner Information")
public class OwnerView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    public OwnerView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    /** Opens the record after a change was saved, and confirms the change there. */
    static void openAfterSave(long ownerId, String confirmation) {
        UI.getCurrent().navigate(OwnerView.class, RecordParameters.of(ownerId));
        new Confirmation(confirmation).open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.getById(RecordParameters.ownerId(event));
        removeAll();
        add(new H1("Owner Information"), contactDetails(owner),
                new HorizontalLayout(
                        action("Edit Owner", EditOwnerView.class, RecordParameters.of(owner.id())),
                        action("Add New Pet", AddPetView.class, RecordParameters.of(owner.id()))),
                new H2("Pets and Visits"));

        var petsOfOwner = pets.findByOwner(owner.id());
        if (petsOfOwner.isEmpty()) {
            add(new Paragraph("No pets are recorded for this owner."));
        }
        petsOfOwner.forEach(pet -> add(new PetCard(owner, pet)));
    }

    private static Component contactDetails(Owner owner) {
        return new DetailList()
                .with("Name", owner.fullName())
                .with("Address", owner.address())
                .with("City", owner.city())
                .with("Telephone", owner.telephone());
    }

    private static Button action(String text, Class<? extends Component> screen, RouteParameters parameters) {
        return new Button(text, click -> UI.getCurrent().navigate(screen, parameters));
    }

    /** One pet with its visits and the actions for this pet. */
    static class PetCard extends VerticalLayout {

        PetCard(Owner owner, PetWithVisits petWithVisits) {
            var pet = petWithVisits.pet();
            var parameters = RecordParameters.of(owner.id(), pet.id());
            addClassName("pet-card");
            add(new DetailList()
                            .with("Name", pet.name())
                            .with("Birth Date", pet.birthDate().toString())
                            .with("Type", pet.type().name()),
                    history(petWithVisits.visits()),
                    new HorizontalLayout(
                            action("Edit Pet", EditPetView.class, parameters),
                            action("Add Visit", BookVisitView.class, parameters)));
        }

        private static Component history(List<Visit> visits) {
            return visits.isEmpty() ? new Paragraph("No visits are recorded for this pet.") : new VisitTable(visits);
        }
    }
}
