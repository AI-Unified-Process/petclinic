package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.shared.ui.DetailList;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = RecordParameters.PET_ROUTE + "/visits/new", layout = MainLayout.class)
@PageTitle("New Visit")
public class BookVisitView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    public BookVisitView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.getById(RecordParameters.ownerId(event));
        var petWithVisits = pets.getByOwnerAndId(owner.id(), RecordParameters.petId(event));
        var pet = petWithVisits.pet();
        var earlierVisits = petWithVisits.visits();

        removeAll();
        add(new H1("New Visit"),
                new DetailList()
                        .with("Name", pet.name())
                        .with("Birth Date", pet.birthDate().toString())
                        .with("Type", pet.type().name())
                        .with("Owner", owner.fullName()),
                new VisitForm(visit -> {
                    pets.insertVisit(pet.id(), visit);
                    OwnerView.openAfterSave(owner.id(), "Your visit has been booked");
                }),
                new H2("Previous Visits"),
                earlierVisits.isEmpty()
                        ? new Paragraph("No visits are recorded for this pet.")
                        : new VisitTable(earlierVisits));
    }
}
