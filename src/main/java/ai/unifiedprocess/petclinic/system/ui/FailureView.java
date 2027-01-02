package ai.unifiedprocess.petclinic.system.ui;

import ai.unifiedprocess.petclinic.system.domain.ResourceNotFoundException;
import ai.unifiedprocess.petclinic.system.domain.UserFacingException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** UC-010 A1 and A2: every failure while a view is prepared, apart from an unknown address. */
@ParentLayout(MainLayout.class)
@PageTitle("Error")
public class FailureView extends ErrorPage<Exception> {

    static final String UNEXPECTED_ERROR = "An unexpected error occurred. Please try again later.";

    private static final Logger LOG = LoggerFactory.getLogger(FailureView.class);

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<Exception> parameter) {
        // BR-003: a failure's own message is shown only when it was written for the user
        for (Throwable t = parameter.getCaughtException(); t != null; t = t.getCause()) {
            if (t instanceof UserFacingException failure) {
                show(failure.getMessage());
                return failure instanceof ResourceNotFoundException
                        ? HttpServletResponse.SC_NOT_FOUND
                        : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            }
        }
        LOG.error("Navigation to '{}' failed", event.getLocation().getPath(), parameter.getCaughtException());
        show(UNEXPECTED_ERROR);
        return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
