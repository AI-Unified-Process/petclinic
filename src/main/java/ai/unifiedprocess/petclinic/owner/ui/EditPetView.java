package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.owner.domain.PetDetails;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-008 Update Pet */
@Route("owners/:ownerId([0-9]+)/pets/:petId([0-9]+)/edit")
@PageTitle("Edit Pet | AIUP PetClinic")
public class EditPetView extends VerticalLayout implements BeforeEnterObserver {

    private final RequestedRecords requested;
    private final PetRepository pets;
    private PetForm form;

    EditPetView(RequestedRecords requested, PetRepository pets) {
        this.requested = requested;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Owner owner = requested.owner(event);
        Pet pet = requested.pet(event, owner);
        form = new PetForm("Update Pet", pets.findTypes(),
                name -> pets.isNameTaken(owner.id(), name, pet.id()),
                details -> form.save(() -> update(owner, pet, details)),
                () -> OwnerFormNavigation.toOwner(owner.id()));
        form.show(pet.details());

        removeAll();
        add(new H1("Edit Pet"), new DetailsList().entry("Owner", owner.contact().name()), form);
    }

    private void update(Owner owner, Pet pet, PetDetails details) {
        pets.update(pet.id(), details);
        OwnerFormNavigation.toOwner(owner.id(), "Pet details has been edited");
    }
}
