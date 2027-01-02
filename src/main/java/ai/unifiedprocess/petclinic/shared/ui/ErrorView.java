package ai.unifiedprocess.petclinic.shared.ui;

import ai.unifiedprocess.petclinic.shared.domain.RecordNotFoundException;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The error page for a screen that cannot be opened. */
@ParentLayout(MainLayout.class)
@PageTitle("Error")
public class ErrorView extends Div implements HasErrorParameter<Exception> {

    private static final Logger log = LoggerFactory.getLogger(ErrorView.class);

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<Exception> parameter) {
        var failure = parameter.getCaughtException();
        log.error("Opening /{} failed", event.getLocation().getPathWithQueryParameters(), failure);
        removeAll();
        add(new FailureMessage(failure));
        return failure instanceof RecordNotFoundException
                ? HttpServletResponse.SC_NOT_FOUND
                : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
}
