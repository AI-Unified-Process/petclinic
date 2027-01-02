package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.system.ui.Facts;
import ai.unifiedprocess.petclinic.system.ui.FormActions;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import ai.unifiedprocess.petclinic.system.ui.Messages;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-008 Update Pet. */
@Route(value = OwnerRoutes.PET + "/edit", layout = MainLayout.class)
@PageTitle("Edit Pet")
public class UpdatePetView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    UpdatePetView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.get(OwnerRoutes.ownerId(event));
        var pet = owner.pet(OwnerRoutes.petId(event));
        var form = new PetForm(pets.findTypes(), name -> pets.isNameTaken(owner.id(), name, pet.id()));
        form.show(pet.details());
        removeAll();
        add(new H2("Edit Pet"),
                new Facts().with("Owner", owner.contact().fullName()),
                form,
                new FormActions("Update Pet", () -> submit(form, owner.id(), pet.id()),
                        () -> OwnerRoutes.openDetails(owner.id())));
    }

    private void submit(PetForm form, int ownerId, int petId) {
        form.submit(pet -> {
            pets.update(petId, pet);
            Messages.success("Pet details has been edited");
            OwnerRoutes.openDetails(ownerId);
        });
    }
}
