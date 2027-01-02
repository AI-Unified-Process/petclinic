package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.owner.domain.VisitRepository;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-009 Book Visit for Pet */
@Route("owners/:ownerId([0-9]+)/pets/:petId([0-9]+)/visits/new")
@PageTitle("New Visit | AIUP PetClinic")
public class NewVisitView extends VerticalLayout implements BeforeEnterObserver {

    private final RequestedRecords requested;
    private final VisitRepository visits;

    NewVisitView(RequestedRecords requested, VisitRepository visits) {
        this.requested = requested;
        this.visits = visits;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Owner owner = requested.owner(event);
        Pet pet = requested.pet(event, owner);

        removeAll();
        add(new H1("New Visit"),
                new DetailsList()
                        .entry("Pet", pet.details().name())
                        .entry("Birth Date", pet.details().birthDate().toString())
                        .entry("Type", pet.details().type().name())
                        .entry("Owner", owner.contact().name()),
                new VisitForm(
                        visit -> {
                            visits.insert(pet.id(), visit);
                            OwnerFormNavigation.toOwner(owner.id(), "Your visit has been booked");
                        },
                        () -> OwnerFormNavigation.toOwner(owner.id())),
                new H2("Previous Visits"),
                new VisitGrid(pet.visits()));
    }
}
