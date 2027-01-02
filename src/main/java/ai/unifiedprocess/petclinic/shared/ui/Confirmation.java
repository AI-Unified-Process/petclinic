package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Tells that a change was saved. It disappears by itself. */
public class Confirmation extends Notification {

    private static final int DURATION_IN_MILLISECONDS = 5000;

    public Confirmation(String text) {
        super(text, DURATION_IN_MILLISECONDS, Position.BOTTOM_CENTER);
        addThemeVariants(NotificationVariant.SUCCESS);
    }
}
