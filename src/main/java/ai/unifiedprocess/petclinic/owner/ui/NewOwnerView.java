package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-003 Register New Owner */
@Route("owners/new")
@PageTitle("New Owner | AIUP PetClinic")
public class NewOwnerView extends VerticalLayout {

    NewOwnerView(OwnerRepository owners) {
        add(new H1("New Owner"),
                new OwnerForm("Add Owner", "There was an error in creating the owner.",
                        contact -> OwnerFormNavigation.toOwner(owners.insert(contact), "New Owner Created"),
                        () -> UI.getCurrent().navigate(FindOwnersView.class)));
    }
}
