package ai.unifiedprocess.petclinic.core.ui;

import com.vaadin.flow.component.Composite;

/**
 * Base of the error views, which implement {@code HasErrorParameter}: renders an {@link ErrorPanel} inside the
 * application shell (UC-010 BR-002). Subclasses declare
 * {@code @ParentLayout(MainLayout.class)} and decide the message.
 */
public abstract class ErrorShellView extends Composite<ErrorPanel> {

    /** Shows the generic message (UC-010 BR-003). */
    protected void showGenericMessage() {
        getContent().showMessage(ErrorPanel.GENERIC_MESSAGE);
    }
}
