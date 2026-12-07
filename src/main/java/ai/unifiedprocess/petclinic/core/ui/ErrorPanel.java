package ai.unifiedprocess.petclinic.core.ui;

import ai.unifiedprocess.petclinic.welcome.ui.ViewWelcomePageView;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

/**
 * Content of the application error view (UC-010 step 3): heading, the message
 * for the user, and a link back to the welcome page.
 */
public class ErrorPanel extends VerticalLayout {

    /** Shown for every failure whose own message may carry technical details. */
    public static final String GENERIC_MESSAGE =
            "An unexpected error occurred. Please try again later.";

    private final Paragraph message = new Paragraph();

    public ErrorPanel() {
        addClassNames("error-panel");
        H2 heading = new H2("Something happened...");
        heading.addClassNames("page-heading");
        add(heading, message, new RouterLink("Back to Home", ViewWelcomePageView.class));
    }

    /** Shows a message the application wrote for the user — never an exception's own text. */
    public void showMessage(String text) {
        message.setText(text);
    }
}
