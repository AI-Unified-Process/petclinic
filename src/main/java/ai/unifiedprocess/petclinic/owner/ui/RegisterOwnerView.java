package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "owners/new", layout = MainLayout.class)
@PageTitle("New Owner")
public class RegisterOwnerView extends VerticalLayout {

    public RegisterOwnerView(OwnerRepository owners) {
        add(new H1("Owner"), new OwnerForm("Add Owner", owner -> {
            var ownerId = owners.insert(owner);
            OwnerView.openAfterSave(ownerId, "New Owner Created");
        }));
    }
}
