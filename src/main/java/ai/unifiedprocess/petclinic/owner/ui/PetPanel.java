package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Pet;
import ai.unifiedprocess.petclinic.system.ui.Facts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** One pet on the Owner Details view, with its visits and actions. */
class PetPanel extends Div {

    PetPanel(int ownerId, Pet pet) {
        addClassName("pet-panel");
        var parameters = OwnerRoutes.of(ownerId, pet.id());
        add(new Facts()
                        .with("Name", pet.details().name())
                        .with("Birth Date", pet.details().birthDate().toString())
                        .with("Type", pet.details().type().name()),
                new VisitHistory(pet.visits()),
                new HorizontalLayout(
                        new Button("Edit Pet", _ -> OwnerRoutes.open(UpdatePetView.class, parameters)),
                        new Button("Add Visit", _ -> OwnerRoutes.open(BookVisitView.class, parameters))));
    }
}
