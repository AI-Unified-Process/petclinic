package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.system.ui.FormActions;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import ai.unifiedprocess.petclinic.system.ui.Messages;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-006 Update Owner. */
@Route(value = OwnerRoutes.OWNER + "/edit", layout = MainLayout.class)
@PageTitle("Edit Owner")
public class UpdateOwnerView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;
    private final OwnerForm form = new OwnerForm();
    private int ownerId;

    UpdateOwnerView(OwnerRepository owners) {
        this.owners = owners;
        add(new H2("Edit Owner"), form,
                new FormActions("Update Owner", this::submit, () -> OwnerRoutes.openDetails(ownerId)));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        ownerId = OwnerRoutes.ownerId(event);
        form.show(owners.get(ownerId).contact());
    }

    private void submit() {
        form.entries().ifPresentOrElse(contact -> {
            owners.update(ownerId, contact);
            Messages.success("Owner Values Updated");
            OwnerRoutes.openDetails(ownerId);
        }, () -> Messages.error("There was an error in updating the owner."));
    }
}
