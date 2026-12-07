package ai.unifiedprocess.petclinic.core.ui;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.router.HasErrorParameter;

/**
 * Base of the error views: renders an {@link ErrorPanel} inside the application
 * shell, so the drawer and header stay usable (UC-010 BR-002).
 *
 * @param <T> the exception the concrete view handles
 */
public abstract class ErrorShellView<T extends Exception> extends Composite<ErrorPanel>
        implements HasErrorParameter<T> {

    /** Shows a message the application wrote for the user. */
    protected void showMessage(String text) {
        getContent().showMessage(text);
    }
}
