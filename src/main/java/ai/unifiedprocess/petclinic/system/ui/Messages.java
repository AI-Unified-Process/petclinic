package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** The two kinds of notification of the application. */
public final class Messages {

    private static final int DURATION_MILLIS = 5000;

    private Messages() {
    }

    public static void success(String text) {
        show(text, NotificationVariant.LUMO_SUCCESS);
    }

    public static void error(String text) {
        show(text, NotificationVariant.LUMO_ERROR);
    }

    private static void show(String text, NotificationVariant variant) {
        Notification.show(text, DURATION_MILLIS, Notification.Position.TOP_CENTER).addThemeVariants(variant);
    }
}
