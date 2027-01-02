package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** UC-010 View Application Error, for every failure except an unknown address. */
@ParentLayout(MainLayout.class)
public class ErrorView extends AbstractErrorView implements HasErrorParameter<Exception> {

    private static final Logger log = LoggerFactory.getLogger(ErrorView.class);

    static final String GENERIC_MESSAGE = "An unexpected error occurred. Please try again later.";

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<Exception> parameter) {
        Exception failure = parameter.getCaughtException();
        if (failure instanceof UserMessageException) {
            log.info("/{}: {}", event.getLocation().getPath(), failure.getMessage());
            showMessage(failure.getMessage());
        } else {
            log.error("Unexpected failure at /{}", event.getLocation().getPath(), failure);
            showMessage(GENERIC_MESSAGE);
        }
        return failure instanceof ResourceNotFoundException
                ? HttpServletResponse.SC_NOT_FOUND
                : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
