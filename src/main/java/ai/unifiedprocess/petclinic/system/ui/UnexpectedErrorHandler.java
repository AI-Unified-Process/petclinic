package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Failures outside a navigation, for example while a form is saved. The user stays on the view with their entries and is
 * told that the action failed; the technical detail goes to the log only (NFR-004).
 */
@Component
public class UnexpectedErrorHandler implements VaadinServiceInitListener, ErrorHandler {

    private static final Logger LOG = LoggerFactory.getLogger(UnexpectedErrorHandler.class);

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(init -> init.getSession().setErrorHandler(this));
    }

    @Override
    public void error(ErrorEvent event) {
        LOG.error("Unexpected error", event.getThrowable());
        if (UI.getCurrent() != null) {
            Messages.error(FailureView.UNEXPECTED_ERROR);
        }
    }
}
