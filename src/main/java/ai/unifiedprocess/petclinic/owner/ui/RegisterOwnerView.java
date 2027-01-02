package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.system.ui.FormActions;
import ai.unifiedprocess.petclinic.system.ui.MainLayout;
import ai.unifiedprocess.petclinic.system.ui.Messages;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** UC-003 Register New Owner. */
@Route(value = "owners/new", layout = MainLayout.class)
@PageTitle("New Owner")
public class RegisterOwnerView extends VerticalLayout {

    private final OwnerRepository owners;
    private final OwnerForm form = new OwnerForm();

    RegisterOwnerView(OwnerRepository owners) {
        this.owners = owners;
        add(new H2("New Owner"), form,
                new FormActions("Add Owner", this::submit, () -> UI.getCurrent().navigate(FindOwnersView.class)));
    }

    private void submit() {
        form.entries().ifPresentOrElse(contact -> {
            int id = owners.insert(contact);
            Messages.success("New Owner Created");
            OwnerRoutes.openDetails(id);
        }, () -> Messages.error("There was an error in creating the owner."));
    }
}
