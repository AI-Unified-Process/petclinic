package ai.unifiedprocess.petclinic.owner.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;

/** The way out of the forms: back to the owner, with a confirmation when something was saved (FR-022). */
final class OwnerFormNavigation {

    private OwnerFormNavigation() {
    }

    static void toOwner(int ownerId) {
        UI.getCurrent().navigate(OwnerDetailsView.class, RequestedRecords.parameters(ownerId));
    }

    static void toOwner(int ownerId, String confirmation) {
        toOwner(ownerId);
        Notification.show(confirmation);
    }
}
