package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.Visit;
import ai.unifiedprocess.petclinic.owner.domain.VisitRepository;
import ai.unifiedprocess.petclinic.system.ui.Facts;
import ai.unifiedprocess.petclinic.system.ui.FormActions;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import ai.unifiedprocess.petclinic.system.ui.Messages;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;

/** UC-009 Book Visit for Pet. */
@Route(value = OwnerRoutes.PET + "/visits/new", layout = MainLayout.class)
@PageTitle("New Visit")
public class BookVisitView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final VisitRepository visits;

    BookVisitView(OwnerRepository owners, VisitRepository visits) {
        this.owners = owners;
        this.visits = visits;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.get(OwnerRoutes.ownerId(event));
        var pet = owner.pet(OwnerRoutes.petId(event));
        var form = new VisitForm();
        form.show(new Visit(LocalDate.now(), ""));
        removeAll();
        add(new H2("New Visit"),
                new Facts()
                        .with("Pet", pet.details().name())
                        .with("Birth Date", pet.details().birthDate().toString())
                        .with("Type", pet.details().type().name())
                        .with("Owner", owner.contact().fullName()),
                form,
                new FormActions("Add Visit", () -> submit(form, owner.id(), pet.id()),
                        () -> OwnerRoutes.openDetails(owner.id())),
                new H3("Previous Visits"),
                new VisitHistory(pet.visits()));
    }

    private void submit(VisitForm form, int ownerId, int petId) {
        form.entries().ifPresent(visit -> {
            visits.insert(petId, visit);
            Messages.success("Your visit has been booked");
            OwnerRoutes.openDetails(ownerId);
        });
    }
}
