package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.Owner;
import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-006 Update Owner */
@Route("owners/:ownerId([0-9]+)/edit")
@PageTitle("Edit Owner | AIUP PetClinic")
public class EditOwnerView extends VerticalLayout implements BeforeEnterObserver {

    private final RequestedRecords requested;
    private final OwnerRepository owners;

    EditOwnerView(RequestedRecords requested, OwnerRepository owners) {
        this.requested = requested;
        this.owners = owners;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Owner owner = requested.owner(event);
        OwnerForm form = new OwnerForm("Update Owner", "There was an error in updating the owner.",
                contact -> {
                    owners.update(owner.id(), contact);
                    OwnerFormNavigation.toOwner(owner.id(), "Owner Values Updated");
                },
                () -> OwnerFormNavigation.toOwner(owner.id()));
        form.show(owner.contact());

        removeAll();
        add(new H1("Edit Owner"), form);
    }
}
