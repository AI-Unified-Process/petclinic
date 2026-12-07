package ai.unifiedprocess.petclinic.core.ui;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application error view for a data read that fails after navigation — a lazy
 * grid fetch (UC-002 A2, A3). Shows the generic message only; the failure goes
 * to the server log.
 */
@ParentLayout(MainLayout.class)
@PageTitle("Error")
public class ViewDataUnavailableErrorView extends ErrorShellView<ViewDataUnavailableException> {

    private static final Logger LOG = LoggerFactory.getLogger(ViewDataUnavailableErrorView.class);

    @Override
    public int setErrorParameter(BeforeEnterEvent event,
            ErrorParameter<ViewDataUnavailableException> parameter) {
        LOG.error("View data could not be retrieved", parameter.getException());
        // UC-010 BR-003: generic message only, technical details stay in the log.
        showMessage(ErrorPanel.GENERIC_MESSAGE);
        return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
