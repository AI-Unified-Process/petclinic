package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.server.DefaultErrorHandler;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandlerUtil;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/**
 * Leads a failure that happens after navigation, for example while a list loads its next rows or a form is saved, to
 * the error view as well.
 */
@Component
public class FailureOutsideNavigation implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(init -> init.getSession().setErrorHandler(new Handler()));
    }

    private static class Handler extends DefaultErrorHandler {

        @Override
        public void error(ErrorEvent event) {
            Throwable failure = event.getThrowable();
            // the framework redirects only when the exception's class is exactly the one the error view handles
            boolean shown = shouldHandle(failure)
                    && ErrorHandlerUtil.handleErrorByRedirectingToErrorView(new Exception(failure));
            if (!shown) {
                super.error(event);
            }
        }
    }
}
