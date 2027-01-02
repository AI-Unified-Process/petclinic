package ai.unifiedprocess.petclinic.shared.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Shows the error page for a failure on an open screen, for example when a save fails because the database is down.
 * Failures while a screen is opened are handled by {@link ErrorView}.
 */
@Component
class FailureInsideFrame implements VaadinServiceInitListener, ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(FailureInsideFrame.class);

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(init -> init.getSession().setErrorHandler(this));
    }

    @Override
    public void error(ErrorEvent event) {
        log.error("An action of the user failed", event.getThrowable());
        var ui = UI.getCurrent();
        if (ui != null) {
            ui.getChildren()
                    .filter(MainLayout.class::isInstance)
                    .map(MainLayout.class::cast)
                    .findFirst()
                    .ifPresent(frame -> frame.setContent(new FailureMessage(event.getThrowable())));
        }
    }
}
