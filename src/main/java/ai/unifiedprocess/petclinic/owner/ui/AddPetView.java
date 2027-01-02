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

/** UC-007 Add Pet to Owner. */
@Route(value = OwnerRoutes.OWNER + "/pets/new", layout = MainLayout.class)
@PageTitle("New Pet")
public class AddPetView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    AddPetView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.get(OwnerRoutes.ownerId(event));
        var form = new PetForm(pets.findTypes(), name -> pets.isNameTaken(owner.id(), name, null));
        removeAll();
        add(new H2("New Pet"),
                new Facts().with("Owner", owner.contact().fullName()),
                form,
                new FormActions("Add Pet", () -> submit(form, owner.id()), () -> OwnerRoutes.openDetails(owner.id())));
    }

    private void submit(PetForm form, int ownerId) {
        form.submit(pet -> {
            pets.insert(ownerId, pet);
            Messages.success("New Pet has been Added");
            OwnerRoutes.openDetails(ownerId);
        });
    }
}
