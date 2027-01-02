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

@Route(value = RecordParameters.OWNER_ROUTE + "/pets/new", layout = MainLayout.class)
@PageTitle("New Pet")
public class AddPetView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final PetRepository pets;

    public AddPetView(OwnerRepository owners, PetRepository pets) {
        this.owners = owners;
        this.pets = pets;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.getById(RecordParameters.ownerId(event));
        var form = new PetForm(pets, owner.id(), "Add Pet", pet -> {
            pets.insert(owner.id(), pet);
            OwnerView.openAfterSave(owner.id(), "New Pet has been Added");
        });
        removeAll();
        add(new H1("New Pet"), new DetailList().with("Owner", owner.fullName()), form);
    }
}
