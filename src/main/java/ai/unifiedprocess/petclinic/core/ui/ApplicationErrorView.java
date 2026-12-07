package ai.unifiedprocess.petclinic.core.ui;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UC-010 A2 Unexpected Error: any failure while a view is prepared, rendered
 * with the generic message inside the shell. UC-002 A2 shows this view when
 * the veterinarians cannot be retrieved during navigation.
 */
@ParentLayout(MainLayout.class)
public class ApplicationErrorView extends ErrorShellView
        implements HasErrorParameter<Exception> {

    private static final Logger LOG = LoggerFactory.getLogger(ApplicationErrorView.class);

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<Exception> parameter) {
        LOG.error("Unexpected error while navigating to '{}'",
                event.getLocation().getPath(), parameter.getCaughtException());
        // UC-010 BR-003: the failure's own message may carry internals; never shown.
        showGenericMessage();
        return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
