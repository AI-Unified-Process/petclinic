package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.owner.domain.PetRepository;
import ai.unifiedprocess.petclinic.shared.ui.DetailList;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = RecordParameters.PET_ROUTE + "/edit", layout = MainLayout.class)
@PageTitle("Edit Pet")
public class EditPetView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    public EditPetView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.getById(RecordParameters.ownerId(event));
        var pet = pets.getByOwnerAndId(owner.id(), RecordParameters.petId(event)).pet();
        var form = new PetForm(pets, owner.id(), "Update Pet", corrected -> {
            pets.update(corrected);
            OwnerView.openAfterSave(owner.id(), "Pet details has been edited");
        });
        form.read(pet);
        removeAll();
        add(new H1("Pet"), new DetailList().with("Owner", owner.fullName()), form);
    }
}
