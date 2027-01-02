package ai.unifiedprocess.petclinic.owner.ui;

import ai.unifiedprocess.petclinic.owner.domain.OwnerRepository;
import ai.unifiedprocess.petclinic.shared.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = RecordParameters.OWNER_ROUTE + "/edit", layout = MainLayout.class)
@PageTitle("Edit Owner")
public class EditOwnerView extends VerticalLayout implements BeforeEnterObserver {

    private final OwnerRepository owners;

    public EditOwnerView(OwnerRepository owners) {
        this.owners = owners;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var owner = owners.getById(RecordParameters.ownerId(event));
        var form = new OwnerForm("Update Owner", corrected -> {
            owners.update(corrected);
            OwnerView.openAfterSave(owner.id(), "Owner Values Updated");
        });
        form.read(owner);
        removeAll();
        add(new H1("Owner"), form);
    }
}
