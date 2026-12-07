package ai.unifiedprocess.petclinic.core.ui;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The application error view for a data read that fails after navigation
 * (UC-002 A3): replaces the partially loaded view inside the shell and shows
 * the generic message (UC-010 BR-002, BR-003).
 */
@ParentLayout(MainLayout.class)
public class ViewDataUnavailableErrorView extends ErrorShellView
        implements HasErrorParameter<ViewDataUnavailableException> {

    private static final Logger LOG = LoggerFactory.getLogger(ViewDataUnavailableErrorView.class);

    @Override
    public int setErrorParameter(BeforeEnterEvent event,
            ErrorParameter<ViewDataUnavailableException> parameter) {
        LOG.error("Data of '{}' could not be retrieved",
                event.getLocation().getPath(), parameter.getCaughtException());
        // UC-010 BR-003: no technical details, only the generic message.
        showGenericMessage();
        return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
