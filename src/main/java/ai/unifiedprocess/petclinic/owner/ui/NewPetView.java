package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.PetDetails;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-007 Add Pet to Owner */
@Route("owners/:ownerId([0-9]+)/pets/new")
@PageTitle("New Pet | AIUP PetClinic")
public class NewPetView extends VerticalLayout implements BeforeEnterObserver {

    private final RequestedRecords requested;
    private final PetRepository pets;
    private PetForm form;

    NewPetView(RequestedRecords requested, PetRepository pets) {
        this.requested = requested;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Owner owner = requested.owner(event);
        form = new PetForm("Add Pet", pets.findTypes(),
                name -> pets.isNameTaken(owner.id(), name, null),
                pet -> form.save(() -> insert(owner, pet)),
                () -> OwnerFormNavigation.toOwner(owner.id()));

        removeAll();
        add(new H1("New Pet"), new DetailsList().entry("Owner", owner.contact().name()), form);
    }

    private void insert(Owner owner, PetDetails pet) {
        pets.insert(owner.id(), pet);
        OwnerFormNavigation.toOwner(owner.id(), "New Pet has been Added");
    }
}
